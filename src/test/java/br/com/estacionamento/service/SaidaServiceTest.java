package br.com.estacionamento.service;

import br.com.estacionamento.dominio.FormaPagamento;
import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.SaidaDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.persistencia.EmMemoriaTicketRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaidaServiceTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 30, 10, 0);

    private EmMemoriaTicketRepository repository;
    private SaidaService saidaService;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        repository = new EmMemoriaTicketRepository();
        saidaService = new SaidaService(repository);
        ticket = new Ticket("T001", "ABC1D23", ENTRADA);
        repository.salvar(ticket);
    }

    private static void assertValor(String esperado, BigDecimal valor) {
        assertEquals(0, new BigDecimal(esperado).compareTo(valor),
                "esperado R$ " + esperado + " mas foi R$ " + valor);
    }

    @Test
    void deveLiberarSaidaDuranteCortesiaERegistrar() {
        SaidaDTO resposta = saidaService.validarSaida("T001", null, ENTRADA.plusMinutes(10));

        assertTrue(resposta.isLiberada());
        assertTrue(resposta.isCortesia());
        assertValor("0.00", resposta.getValorDevido());
        assertFalse(ticket.isAberto());
        assertTrue(ticket.isSaidaCortesia());
    }

    @Test
    void deveNegarSaidaSemPagamento() {
        SaidaDTO resposta = saidaService.validarSaida("T001", null, ENTRADA.plusMinutes(30));

        assertFalse(resposta.isLiberada());
        assertFalse(resposta.isPago());
        assertValor("15.00", resposta.getValorDevido());
        assertTrue(ticket.isAberto());
    }

    @Test
    void deveLiberarSaidaComPagamento() {
        ticket.registrarPagamento(FormaPagamento.PIX, ENTRADA.plusMinutes(25));

        SaidaDTO resposta = saidaService.validarSaida("T001", null, ENTRADA.plusMinutes(30));

        assertTrue(resposta.isLiberada());
        assertTrue(resposta.isPago());
        assertFalse(resposta.isCortesia());
        assertValor("0.00", resposta.getValorDevido());
        assertFalse(ticket.isSaidaCortesia());
    }

    @Test
    void naoDeveLiberarOMesmoTicketDuasVezes() {
        assertTrue(saidaService.validarSaida("T001", null, ENTRADA.plusMinutes(5)).isLiberada());

        SaidaDTO segunda = saidaService.validarSaida("T001", null, ENTRADA.plusMinutes(10));

        assertFalse(segunda.isLiberada());
        assertEquals("Saída negada: ticket já utilizado.", segunda.getMensagem());
    }

    @Test
    void deveLocalizarTicketPelaPlaca() {
        SaidaDTO resposta = saidaService.validarSaida(null, "abc-1d23", ENTRADA.plusMinutes(10));

        assertTrue(resposta.isLiberada());
        assertEquals("T001", resposta.getCodigoTicket());
    }

    @Test
    void placaReincidenteUsaOTicketEmAbertoENaoOAntigoJaPago() {
        // ontem: pagou e saiu
        Ticket ontem = new Ticket("T-ONTEM", "XYZ9A99", ENTRADA.minusDays(1));
        repository.salvar(ontem);
        ontem.registrarPagamento(FormaPagamento.PIX, ENTRADA.minusDays(1).plusMinutes(40));
        ontem.registrarSaida(ENTRADA.minusDays(1).plusMinutes(45));

        // hoje: entrou de novo e não pagou
        Ticket hoje = new Ticket("T-HOJE", "XYZ9A99", ENTRADA);
        repository.salvar(hoje);

        SaidaDTO resposta = saidaService.validarSaida(null, "XYZ9A99", ENTRADA.plusHours(3));

        assertFalse(resposta.isLiberada());
        assertEquals("T-HOJE", resposta.getCodigoTicket());
    }

    @Test
    void deveNegarSaidaQuandoTicketNaoExistir() {
        SaidaDTO resposta = saidaService.validarSaida("INEXISTENTE", null, LocalDateTime.now());

        assertFalse(resposta.isLiberada());
        assertEquals("Saída negada: ticket não encontrado.", resposta.getMensagem());
    }

    @Test
    void deveExigirCodigoOuPlaca() {
        LocalDateTime agora = LocalDateTime.now();
        assertThrows(RegraNegocioException.class, () -> saidaService.validarSaida(null, null, agora));
        assertThrows(RegraNegocioException.class, () -> saidaService.validarSaida("T001", "ABC1D23", agora));
    }

    @Test
    void naoDeveAceitarHorarioAnteriorAEntrada() {
        assertThrows(RegraNegocioException.class,
                () -> saidaService.validarSaida("T001", null, ENTRADA.minusMinutes(1)));
    }
}
