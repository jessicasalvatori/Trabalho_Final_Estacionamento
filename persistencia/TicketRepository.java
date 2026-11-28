package persistencia;

import dominio.Ticket;

import java.util.List;

public interface TicketRepository {

    void salvar(Ticket ticket);

    Ticket buscarPorCodigo(String codigo);

    Ticket buscarPorPlaca(String placa);

    List<Ticket> listarTodos();
}