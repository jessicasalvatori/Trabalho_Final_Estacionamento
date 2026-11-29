package br.com.estacionamento.service;

import br.com.estacionamento.dominio.FormaPagamento;
import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.LinhaRelatorioDTO;
import br.com.estacionamento.dto.RelatorioDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.persistencia.EmMemoriaPagamentoRepository;
import br.com.estacionamento.persistencia.EmMemoriaTicketRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cenário (novembro de 2026):
 *  dia 10: T1 paga R$ 15,00 às 09:40 | T2 paga R$ 24,00 às 12:30 | T3 cortesia, sai às 10:12
 *          T5 paga R$ 19,50 às 23:59:59 (último instante do dia)
 *  dia 11: T6 paga R$ 15,00 exatamente às 00:00:00 | T4 entra dia 10 23:50 e sai em cortesia dia 11 00:02
 *  outubro: T7 paga R$ 15,00 em 31/10 23:40 | dezembro: T8 paga R$ 15,00 em 01/12 00:50
 *  não entram no relatório: ticket em aberto (T9) e ticket pago que ainda não saiu conta só o pagamento (T2)
 */
class RelatorioServiceTest {

    private static final LocalDate DIA_10 = LocalDate.of(2026, 11, 10);
    private static final LocalDate DIA_11 = LocalDate.of(2026, 11, 11);
    private static final YearMonth NOVEMBRO = YearMonth.of(2026, 11);

    private EmMemoriaTicketRepository ticketRepository;
    private EmMemoriaPagamentoRepository pagamentoRepository;
    private RelatorioService relatorioService;

    @BeforeEach
    void setUp() {
        ticketRepository = new EmMemoriaTicketRepository();
        pagamentoRepository = new EmMemoriaPagamentoRepository();
        relatorioService = new RelatorioService(pagamentoRepository, ticketRepository);

        pagoESaiu("T1", at(DIA_10, 9, 0, 0), at(DIA_10, 9, 40, 0), at(DIA_10, 9, 45, 0));
        pago("T2", at(DIA_10, 10, 0, 0), at(DIA_10, 12, 30, 0)); // pagou e ainda não saiu
        cortesia("T3", at(DIA_10, 10, 5, 0), at(DIA_10, 10, 12, 0));
        cortesia("T4", at(DIA_10, 23, 50, 0), at(DIA_11, 0, 2, 0));
        pagoESaiu("T5", at(DIA_10, 22, 30, 0), at(DIA_10, 23, 59, 59), at(DIA_11, 0, 5, 0));
        pagoESaiu("T6", at(DIA_10, 23, 0, 0), at(DIA_11, 0, 0, 0), at(DIA_11, 0, 3, 0));
        pagoESaiu("T7", LocalDateTime.of(2026, 10, 31, 23, 0), LocalDateTime.of(2026, 10, 31, 23, 40),
                LocalDateTime.of(2026, 10, 31, 23, 45));
        pagoESaiu("T8", LocalDateTime.of(2026, 12, 1, 0, 10), LocalDateTime.of(2026, 12, 1, 0, 50),
                LocalDateTime.of(2026, 12, 1, 0, 55));
        ticketRepository.salvar(new Ticket("T9", "OPE1N00", at(DIA_10, 15, 0, 0))); // em aberto
    }

    // ------------------------------------------------------------------ total recebido

    @Test
    void totalRecebidoPorDia() {
        assertValor("58.50", relatorioService.totalRecebidoNoDia(DIA_10)); // 15 + 24 + 19,50
        assertValor("15.00", relatorioService.totalRecebidoNoDia(DIA_11));
    }

    @Test
    void totalRecebidoPorMes() {
        assertValor("73.50", relatorioService.totalRecebidoNoMes(NOVEMBRO));
        assertValor("15.00", relatorioService.totalRecebidoNoMes(YearMonth.of(2026, 10)));
        assertValor("15.00", relatorioService.totalRecebidoNoMes(YearMonth.of(2026, 12)));
    }

    @Test
    void periodoSemMovimentoTotalizaZero() {
        assertValor("0.00", relatorioService.totalRecebidoNoDia(LocalDate.of(2026, 11, 20)));
        assertEquals(0, relatorioService.quantidadeCortesiasNoMes(YearMonth.of(2026, 9)));
    }

    @Test
    void limitesDoDia() {
        // 23:59:59 pertence ao dia 10; 00:00:00 já pertence ao dia 11
        RelatorioDTO dia10 = relatorioService.gerarRelatorioDiario(DIA_10);
        RelatorioDTO dia11 = relatorioService.gerarRelatorioDiario(DIA_11);
        assertEquals(3, dia10.getQuantidadePagamentos());
        assertEquals(1, dia11.getQuantidadePagamentos());
    }

    // ------------------------------------------------------------------ cortesias

    @Test
    void cortesiasPorDiaContamPelaDataDeSaida() {
        assertEquals(1, relatorioService.quantidadeCortesiasNoDia(DIA_10)); // T3
        assertEquals(1, relatorioService.quantidadeCortesiasNoDia(DIA_11)); // T4 entrou no dia 10, saiu no 11
    }

    @Test
    void cortesiasPorMes() {
        assertEquals(2, relatorioService.quantidadeCortesiasNoMes(NOVEMBRO));
        assertEquals(0, relatorioService.quantidadeCortesiasNoMes(YearMonth.of(2026, 10)));
    }

    @Test
    void ticketPagoOuEmAbertoNaoContaComoCortesia() {
        long cortesias = ticketRepository.listarTodos().stream().filter(Ticket::isSaidaCortesia).count();
        assertEquals(2, cortesias); // só T3 e T4, mesmo T1/T5/T6 tendo saído e T9 estando em aberto
    }

    // ------------------------------------------------------------------ relatório completo

    @Test
    void relatorioDiarioDetalhaPorHora() {
        RelatorioDTO r = relatorioService.gerarRelatorioDiario(DIA_10);

        assertEquals("DIA", r.getTipo());
        assertTrue(r.getPeriodo().startsWith("10/11/2026"));
        assertValor("58.50", r.getTotalRecebido());
        assertEquals(3, r.getQuantidadePagamentos());
        assertEquals(1, r.getQuantidadeCortesias());
        assertValor("19.50", r.getTicketMedio());

        List<LinhaRelatorioDTO> linhas = r.getDetalhamento();
        assertEquals(4, linhas.size());
        assertLinha(linhas.get(0), "09:00 às 09:59", "15.00", 1, 0);
        assertLinha(linhas.get(1), "10:00 às 10:59", "0.00", 0, 1);
        assertLinha(linhas.get(2), "12:00 às 12:59", "24.00", 1, 0);
        assertLinha(linhas.get(3), "23:00 às 23:59", "19.50", 1, 0);
    }

    @Test
    void relatorioMensalDetalhaPorDia() {
        RelatorioDTO r = relatorioService.gerarRelatorioMensal(NOVEMBRO);

        assertEquals("MES", r.getTipo());
        assertEquals("Novembro de 2026", r.getPeriodo());
        assertValor("73.50", r.getTotalRecebido());
        assertEquals(4, r.getQuantidadePagamentos());
        assertEquals(2, r.getQuantidadeCortesias());

        List<LinhaRelatorioDTO> linhas = r.getDetalhamento();
        assertEquals(2, linhas.size());
        assertTrue(linhas.get(0).getRotulo().startsWith("10/11"));
        assertLinha(linhas.get(0), linhas.get(0).getRotulo(), "58.50", 3, 1);
        assertTrue(linhas.get(1).getRotulo().startsWith("11/11"));
        assertLinha(linhas.get(1), linhas.get(1).getRotulo(), "15.00", 1, 1);
    }

    @Test
    void detalhamentoFechaComOsTotais() {
        RelatorioDTO r = relatorioService.gerarRelatorioMensal(NOVEMBRO);

        BigDecimal soma = r.getDetalhamento().stream()
                .map(LinhaRelatorioDTO::getTotalRecebido)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pagamentos = r.getDetalhamento().stream().mapToLong(LinhaRelatorioDTO::getQuantidadePagamentos).sum();
        long cortesias = r.getDetalhamento().stream().mapToLong(LinhaRelatorioDTO::getQuantidadeCortesias).sum();

        assertValor(r.getTotalRecebido().toPlainString(), soma);
        assertEquals(r.getQuantidadePagamentos(), pagamentos);
        assertEquals(r.getQuantidadeCortesias(), cortesias);
    }

    @Test
    void relatorioVazio() {
        RelatorioDTO r = relatorioService.gerarRelatorioDiario(LocalDate.of(2026, 11, 20));

        assertTrue(r.isVazio());
        assertTrue(r.getDetalhamento().isEmpty());
        assertValor("0.00", r.getTotalRecebido());
        assertValor("0.00", r.getTicketMedio());
    }

    @Test
    void naoMisturaMesesVizinhos() {
        RelatorioDTO r = relatorioService.gerarRelatorioMensal(NOVEMBRO);
        assertFalse(r.getDetalhamento().stream().anyMatch(l -> l.getRotulo().startsWith("31/10")));
        assertFalse(r.getDetalhamento().stream().anyMatch(l -> l.getRotulo().startsWith("01/12")));
    }

    @Test
    void exigeDataEMes() {
        assertThrows(RegraNegocioException.class, () -> relatorioService.totalRecebidoNoDia(null));
        assertThrows(RegraNegocioException.class, () -> relatorioService.gerarRelatorioMensal(null));
        assertThrows(IllegalArgumentException.class, () -> new RelatorioService(null, ticketRepository));
    }

    // ------------------------------------------------------------------ auxiliares

    private static LocalDateTime at(LocalDate dia, int hora, int minuto, int segundo) {
        return dia.atTime(hora, minuto, segundo);
    }

    private Ticket pago(String codigo, LocalDateTime entrada, LocalDateTime pagamento) {
        Ticket ticket = new Ticket(codigo, "ABC1234", entrada);
        ticketRepository.salvar(ticket);
        Pagamento p = ticket.registrarPagamento(FormaPagamento.PIX, pagamento);
        pagamentoRepository.salvar(p);
        return ticket;
    }

    private void pagoESaiu(String codigo, LocalDateTime entrada, LocalDateTime pagamento, LocalDateTime saida) {
        pago(codigo, entrada, pagamento).registrarSaida(saida);
    }

    private void cortesia(String codigo, LocalDateTime entrada, LocalDateTime saida) {
        Ticket ticket = new Ticket(codigo, "XYZ9A87", entrada);
        ticketRepository.salvar(ticket);
        ticket.registrarSaida(saida);
    }

    private static void assertValor(String esperado, BigDecimal valor) {
        assertEquals(0, new BigDecimal(esperado).compareTo(valor),
                "esperado R$ " + esperado + " mas foi R$ " + valor);
    }

    private static void assertLinha(LinhaRelatorioDTO linha, String rotulo, String total,
                                    long pagamentos, long cortesias) {
        assertEquals(rotulo, linha.getRotulo());
        assertValor(total, linha.getTotalRecebido());
        assertEquals(pagamentos, linha.getQuantidadePagamentos());
        assertEquals(cortesias, linha.getQuantidadeCortesias());
    }
}
