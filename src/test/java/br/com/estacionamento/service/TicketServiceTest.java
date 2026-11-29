package br.com.estacionamento.service;

import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.excecao.TicketNaoEncontradoException;
import br.com.estacionamento.persistencia.EmMemoriaTicketRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketServiceTest {

    private EmMemoriaTicketRepository repository;
    private TicketService service;

    @BeforeEach
    void setUp() {
        repository = new EmMemoriaTicketRepository();
        service = new TicketService(repository);
    }

    @Test
    void emiteEArmazenaTicketComCodigoPlacaEDataHora() {
        LocalDateTime antes = LocalDateTime.now();

        Ticket ticket = service.emitirTicket("abc-1d23");

        assertNotNull(ticket.getCodigo());
        assertEquals(10, ticket.getCodigo().length());
        assertEquals("ABC1D23", ticket.getPlaca());
        assertTrue(!ticket.getDataHoraEntrada().isBefore(antes));
        assertSame(ticket, repository.buscarPorCodigo(ticket.getCodigo()).orElseThrow());
    }

    @Test
    void geraCodigosDiferentes() {
        Ticket t1 = service.emitirTicket("AAA1A11");
        Ticket t2 = service.emitirTicket("BBB2B22");
        assertNotEquals(t1.getCodigo(), t2.getCodigo());
    }

    @Test
    void naoEmiteSegundoTicketParaPlacaComTicketEmAberto() {
        service.emitirTicket("ABC1D23");
        assertThrows(RegraNegocioException.class, () -> service.emitirTicket("ABC1D23"));
    }

    @Test
    void emiteNovamenteDepoisQueOVeiculoSaiu() {
        Ticket primeiro = service.emitirTicket("ABC1D23");
        primeiro.registrarSaida(primeiro.getDataHoraEntrada().plusMinutes(5));

        Ticket segundo = service.emitirTicket("ABC1D23");

        assertNotEquals(primeiro.getCodigo(), segundo.getCodigo());
    }

    @Test
    void validaDadosObrigatorios() {
        assertThrows(RegraNegocioException.class, () -> service.emitirTicket(" "));
        assertThrows(RegraNegocioException.class, () -> service.emitirTicket(null));
        assertThrows(RegraNegocioException.class, () -> service.emitirTicket("PLACA-INVALIDA"));
        assertThrows(IllegalArgumentException.class, () -> new TicketService(null));
    }

    @Test
    void buscaPorCodigo() {
        Ticket ticket = service.emitirTicket("ABC1234");
        assertSame(ticket, service.buscarPorCodigo(ticket.getCodigo()));
        assertThrows(TicketNaoEncontradoException.class, () -> service.buscarPorCodigo("NAOEXISTE"));
    }
}
