package br.com.estacionamento.persistencia;

import br.com.estacionamento.dominio.Periodo;
import br.com.estacionamento.dominio.Ticket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Implementação em memória do TicketRepository, usada nos testes unitários dos serviços. */
public class EmMemoriaTicketRepository implements TicketRepository {

    private final List<Ticket> tickets = new ArrayList<>();

    @Override
    public void salvar(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("O ticket não pode ser nulo.");
        }
        if (existeCodigo(ticket.getCodigo())) {
            throw new IllegalArgumentException("Já existe um ticket com esse código.");
        }
        tickets.add(ticket);
    }

    @Override
    public void atualizar(Ticket ticket) {
        if (ticket == null || !existeCodigo(ticket.getCodigo())) {
            throw new IllegalArgumentException("Ticket não encontrado para atualização.");
        }
        // A lista guarda a mesma referência; as alterações já estão refletidas.
    }

    @Override
    public Optional<Ticket> buscarPorCodigo(String codigo) {
        return tickets.stream()
                .filter(t -> t.getCodigo().equals(codigo))
                .findFirst();
    }

    @Override
    public Optional<Ticket> buscarAbertoPorPlaca(String placa) {
        String normalizada = Ticket.normalizarPlaca(placa);
        return tickets.stream()
                .filter(t -> t.getPlaca().equals(normalizada) && t.isAberto())
                .max(Comparator.comparing(Ticket::getDataHoraEntrada));
    }

    @Override
    public boolean existeCodigo(String codigo) {
        return buscarPorCodigo(codigo).isPresent();
    }

    @Override
    public List<Ticket> listarAbertos() {
        return tickets.stream()
                .filter(Ticket::isAberto)
                .sorted(Comparator.comparing(Ticket::getDataHoraEntrada))
                .toList();
    }

    @Override
    public List<Ticket> listarTodos() {
        return new ArrayList<>(tickets);
    }

    @Override
    public long contarSaidasCortesiaNoPeriodo(Periodo periodo) {
        return listarSaidasCortesiaNoPeriodo(periodo).size();
    }

    @Override
    public List<Ticket> listarSaidasCortesiaNoPeriodo(Periodo periodo) {
        return tickets.stream()
                .filter(t -> t.isSaidaCortesia() && periodo.contem(t.getDataHoraSaida()))
                .sorted(Comparator.comparing(Ticket::getDataHoraSaida))
                .toList();
    }
}
