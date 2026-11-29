package br.com.estacionamento.dominio;

import br.com.estacionamento.excecao.RegraNegocioException;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodoTest {

    @Test
    void diaVaiDaMeiaNoiteAteAMeiaNoiteSeguinte() {
        Periodo p = Periodo.doDia(LocalDate.of(2026, 11, 30));

        assertEquals(LocalDateTime.of(2026, 11, 30, 0, 0), p.getInicio());
        assertEquals(LocalDateTime.of(2026, 12, 1, 0, 0), p.getFim());
        assertTrue(p.contem(LocalDateTime.of(2026, 11, 30, 0, 0)));
        assertTrue(p.contem(LocalDateTime.of(2026, 11, 30, 23, 59, 59)));
        assertFalse(p.contem(LocalDateTime.of(2026, 12, 1, 0, 0)));
        assertFalse(p.contem(LocalDateTime.of(2026, 11, 29, 23, 59, 59)));
        assertFalse(p.contem(null));
    }

    @Test
    void mesVaiDoDiaPrimeiroAoPrimeiroDiaDoMesSeguinte() {
        Periodo p = Periodo.doMes(YearMonth.of(2026, 12));

        assertEquals(LocalDateTime.of(2026, 12, 1, 0, 0), p.getInicio());
        assertEquals(LocalDateTime.of(2027, 1, 1, 0, 0), p.getFim());
        assertTrue(p.contem(LocalDateTime.of(2026, 12, 31, 23, 59, 59)));
        assertFalse(p.contem(LocalDateTime.of(2027, 1, 1, 0, 0)));
        assertEquals("Dezembro de 2026", p.getDescricao());
    }

    @Test
    void fevereiroDeAnoNaoBissexto() {
        Periodo p = Periodo.doMes(YearMonth.of(2027, 2));
        assertEquals(LocalDateTime.of(2027, 3, 1, 0, 0), p.getFim());
    }

    @Test
    void exigeDataOuMes() {
        assertThrows(RegraNegocioException.class, () -> Periodo.doDia(null));
        assertThrows(RegraNegocioException.class, () -> Periodo.doMes(null));
    }
}
