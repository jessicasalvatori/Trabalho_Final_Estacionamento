package br.com.estacionamento.dominio;

import br.com.estacionamento.excecao.RegraNegocioException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 30, 10, 0, 0);

    private Ticket novoTicket() {
        return new Ticket("T1", "ABC1234", ENTRADA);
    }

    private static void assertValor(String esperado, BigDecimal valor) {
        assertEquals(0, new BigDecimal(esperado).compareTo(valor),
                "esperado R$ " + esperado + " mas foi R$ " + valor);
    }

    @Test
    void cortesiaAteQuinzeMinutosInclusive() {
        Ticket t = novoTicket();
        assertTrue(t.estaNaCortesia(ENTRADA.plusMinutes(15)));
        assertValor("0.00", t.calcularValor(ENTRADA.plusMinutes(15)));
        assertFalse(t.estaNaCortesia(ENTRADA.plusMinutes(15).plusSeconds(1)));
    }

    @Test
    void tarifaFixaAteUmaHoraInclusive() {
        Ticket t = novoTicket();
        assertValor("15.00", t.calcularValor(ENTRADA.plusMinutes(15).plusSeconds(1)));
        assertValor("15.00", t.calcularValor(ENTRADA.plusMinutes(16)));
        assertValor("15.00", t.calcularValor(ENTRADA.plusHours(1)));
    }

    @Test
    void cobraHoraExtraOuFracao() {
        Ticket t = novoTicket();
        assertValor("19.50", t.calcularValor(ENTRADA.plusHours(1).plusSeconds(1)));
        assertValor("19.50", t.calcularValor(ENTRADA.plusHours(1).plusMinutes(1)));
        assertValor("19.50", t.calcularValor(ENTRADA.plusHours(2)));
        assertValor("24.00", t.calcularValor(ENTRADA.plusHours(2).plusMinutes(1)));
        assertValor("28.50", t.calcularValor(ENTRADA.plusHours(3).plusMinutes(40)));
    }

    @Test
    void rejeitaHorarioNuloOuAnteriorAEntrada() {
        Ticket t = novoTicket();
        assertThrows(RegraNegocioException.class, () -> t.calcularValor(null));
        assertThrows(RegraNegocioException.class, () -> t.podeSair(ENTRADA.minusSeconds(1)));
    }

    @Test
    void validaENormalizaPlaca() {
        assertEquals("ABC1D23", new Ticket("T1", "abc-1d23", ENTRADA).getPlaca());
        assertEquals("ABC1234", new Ticket("T1", " ABC 1234 ", ENTRADA).getPlaca());
        assertThrows(RegraNegocioException.class, () -> new Ticket("T1", "AB1234", ENTRADA));
        assertThrows(RegraNegocioException.class, () -> new Ticket("T1", " ", ENTRADA));
        assertThrows(RegraNegocioException.class, () -> new Ticket(" ", "ABC1234", ENTRADA));
    }

    @Test
    void pagamentoLiberaSaidaForaDaCortesia() {
        Ticket t = novoTicket();
        LocalDateTime saida = ENTRADA.plusMinutes(30);

        assertFalse(t.podeSair(saida));

        Pagamento pagamento = t.registrarPagamento(FormaPagamento.PIX, saida);

        assertNotNull(pagamento);
        assertValor("15.00", pagamento.getValor());
        assertTrue(t.isPago());
        assertTrue(t.podeSair(saida));
        assertValor("0.00", t.calcularValorDevido(saida));
    }

    @Test
    void naoAceitaPagamentoDuplicadoNemNaCortesia() {
        Ticket t = novoTicket();
        assertThrows(RegraNegocioException.class,
                () -> t.registrarPagamento(FormaPagamento.PIX, ENTRADA.plusMinutes(10)));

        t.registrarPagamento(FormaPagamento.PIX, ENTRADA.plusMinutes(30));
        assertThrows(RegraNegocioException.class,
                () -> t.registrarPagamento(FormaPagamento.DINHEIRO, ENTRADA.plusMinutes(31)));
    }

    @Test
    void registraSaidaPorCortesiaUmaUnicaVez() {
        Ticket t = novoTicket();
        t.registrarSaida(ENTRADA.plusMinutes(5));

        assertFalse(t.isAberto());
        assertTrue(t.isSaidaCortesia());
        assertEquals(ENTRADA.plusMinutes(5), t.getDataHoraSaida());
        assertFalse(t.podeSair(ENTRADA.plusMinutes(6)));
        assertThrows(RegraNegocioException.class, () -> t.registrarSaida(ENTRADA.plusMinutes(6)));
    }

    @Test
    void saidaPagaNaoContaComoCortesia() {
        Ticket t = novoTicket();
        t.registrarPagamento(FormaPagamento.CARTAO_DEBITO, ENTRADA.plusMinutes(50));
        t.registrarSaida(ENTRADA.plusMinutes(55));
        assertFalse(t.isSaidaCortesia());
    }

    @Test
    void naoRegistraSaidaComPagamentoPendente() {
        Ticket t = novoTicket();
        assertThrows(RegraNegocioException.class, () -> t.registrarSaida(ENTRADA.plusMinutes(20)));
        assertTrue(t.isAberto());
    }
}
