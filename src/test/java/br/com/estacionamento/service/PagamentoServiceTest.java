package br.com.estacionamento.service;

import br.com.estacionamento.dominio.FormaPagamento;
import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.CobrancaDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.excecao.TicketNaoEncontradoException;
import br.com.estacionamento.persistencia.EmMemoriaPagamentoRepository;
import br.com.estacionamento.persistencia.EmMemoriaTicketRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagamentoServiceTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 30, 10, 0);

    private EmMemoriaTicketRepository ticketRepository;
    private EmMemoriaPagamentoRepository pagamentoRepository;
    private PagamentoService pagamentoService;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticketRepository = new EmMemoriaTicketRepository();
        pagamentoRepository = new EmMemoriaPagamentoRepository();
        pagamentoService = new PagamentoService(ticketRepository, pagamentoRepository);

        ticket = new Ticket("T001", "ABC1D23", ENTRADA);
        ticketRepository.salvar(ticket);
    }

    private static void assertValor(String esperado, BigDecimal valor) {
        assertEquals(0, new BigDecimal(esperado).compareTo(valor),
                "esperado R$ " + esperado + " mas foi R$ " + valor);
    }

    @Test
    void deveConsultarValorDevido() {
        assertValor("15.00", pagamentoService.consultarValorDevido("T001", ENTRADA.plusMinutes(40)));
        assertValor("0.00", pagamentoService.consultarValorDevido("T001", ENTRADA.plusMinutes(10)));
    }

    @Test
    void deveRegistrarPagamentoEAtualizarTicket() {
        Pagamento pagamento = pagamentoService.registrarPagamento(
                "T001", FormaPagamento.PIX, ENTRADA.plusMinutes(40));

        assertNotNull(pagamento);
        assertEquals("T001", pagamento.getCodigoTicket());
        assertValor("15.00", pagamento.getValor());
        assertEquals(FormaPagamento.PIX, pagamento.getFormaPagamento());
        assertTrue(ticket.isPago());
        assertEquals(1, pagamentoRepository.listarTodos().size());
        assertValor("0.00", pagamentoService.consultarValorDevido("T001", ENTRADA.plusMinutes(50)));
    }

    @Test
    void deveInformarSeTicketEstaPago() {
        assertFalse(pagamentoService.verificarSeEstaPago("T001"));
        pagamentoService.registrarPagamento("T001", FormaPagamento.CARTAO_CREDITO, ENTRADA.plusMinutes(40));
        assertTrue(pagamentoService.verificarSeEstaPago("T001"));
    }

    @Test
    void naoDevePermitirPagamentoDuplicado() {
        pagamentoService.registrarPagamento("T001", FormaPagamento.PIX, ENTRADA.plusMinutes(40));

        assertThrows(RegraNegocioException.class, () ->
                pagamentoService.registrarPagamento("T001", FormaPagamento.DINHEIRO, ENTRADA.plusMinutes(41)));

        assertEquals(1, pagamentoRepository.listarTodos().size());
    }

    @Test
    void naoDeveRegistrarPagamentoDuranteCortesia() {
        assertThrows(RegraNegocioException.class, () ->
                pagamentoService.registrarPagamento("T001", FormaPagamento.PIX, ENTRADA.plusMinutes(10)));

        assertFalse(ticket.isPago());
        assertTrue(pagamentoRepository.listarTodos().isEmpty());
    }

    @Test
    void naoDevePagarTicketInexistente() {
        assertThrows(TicketNaoEncontradoException.class, () ->
                pagamentoService.registrarPagamento("NAO_EXISTE", FormaPagamento.PIX, LocalDateTime.now()));
    }

    @Test
    void naoDeveAceitarFormaDePagamentoVazia() {
        assertThrows(RegraNegocioException.class, () ->
                pagamentoService.registrarPagamento("T001", null, ENTRADA.plusMinutes(40)));
        assertThrows(RegraNegocioException.class, () ->
                pagamentoService.registrarPagamento(" ", FormaPagamento.PIX, ENTRADA.plusMinutes(40)));
    }

    @Test
    void naoDevePagarTicketQueJaSaiu() {
        ticket.registrarSaida(ENTRADA.plusMinutes(5));
        assertThrows(RegraNegocioException.class, () ->
                pagamentoService.registrarPagamento("T001", FormaPagamento.PIX, ENTRADA.plusMinutes(40)));
    }

    @Test
    void deveMontarResumoParaOCaixa() {
        CobrancaDTO cobranca = pagamentoService.consultarCobranca("T001", ENTRADA.plusMinutes(75));

        assertEquals("T001", cobranca.getCodigoTicket());
        assertEquals(75, cobranca.getMinutosPermanencia());
        assertEquals("1h 15min", cobranca.getPermanenciaFormatada());
        assertValor("19.50", cobranca.getValorDevido());
        assertTrue(cobranca.isPodePagar());
        assertFalse(cobranca.isCortesia());
    }

    @Test
    void deveListarSomenteTicketsEmAberto() {
        Ticket saiu = new Ticket("T002", "XYZ9A87", ENTRADA);
        ticketRepository.salvar(saiu);
        saiu.registrarSaida(ENTRADA.plusMinutes(3));

        var abertos = pagamentoService.listarTicketsEmAberto(ENTRADA.plusMinutes(20));

        assertEquals(1, abertos.size());
        assertEquals("T001", abertos.get(0).getCodigoTicket());
    }
}
