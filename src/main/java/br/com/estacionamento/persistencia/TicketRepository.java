package br.com.estacionamento.persistencia;

import br.com.estacionamento.dominio.Periodo;
import br.com.estacionamento.dominio.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    void salvar(Ticket ticket);

    void atualizar(Ticket ticket);

    Optional<Ticket> buscarPorCodigo(String codigo);

    Optional<Ticket> buscarAbertoPorPlaca(String placa);

    boolean existeCodigo(String codigo);

    List<Ticket> listarAbertos();

    List<Ticket> listarTodos();

    long contarSaidasCortesiaNoPeriodo(Periodo periodo);

    List<Ticket> listarSaidasCortesiaNoPeriodo(Periodo periodo);
}
