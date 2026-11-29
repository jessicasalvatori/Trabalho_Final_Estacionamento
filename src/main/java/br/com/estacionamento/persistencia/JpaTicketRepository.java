package br.com.estacionamento.persistencia;

import br.com.estacionamento.dominio.Periodo;
import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.excecao.PersistenciaException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Repository
public class JpaTicketRepository implements TicketRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void salvar(Ticket ticket) {
        executar("Erro ao salvar o ticket.", () -> {
            entityManager.persist(ticket);
            entityManager.flush();
            return null;
        });
    }

    @Override
    public void atualizar(Ticket ticket) {
        executar("Erro ao atualizar o ticket.", () -> {
            entityManager.merge(ticket);
            entityManager.flush();
            return null;
        });
    }

    @Override
    public Optional<Ticket> buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        return executar("Erro ao buscar o ticket.",
                () -> Optional.ofNullable(entityManager.find(Ticket.class, codigo.trim())));
    }

    @Override
    public Optional<Ticket> buscarAbertoPorPlaca(String placa) {
        if (placa == null) {
            return Optional.empty();
        }
        return executar("Erro ao buscar o ticket pela placa.", () ->
                entityManager.createQuery(
                                "select t from Ticket t "
                                        + "where t.placa = :placa and t.dataHoraSaida is null "
                                        + "order by t.dataHoraEntrada desc",
                                Ticket.class)
                        .setParameter("placa", Ticket.normalizarPlaca(placa))
                        .setMaxResults(1)
                        .getResultStream()
                        .findFirst());
    }

    @Override
    public boolean existeCodigo(String codigo) {
        return buscarPorCodigo(codigo).isPresent();
    }

    @Override
    public List<Ticket> listarAbertos() {
        return executar("Erro ao listar os tickets em aberto.", () ->
                entityManager.createQuery(
                                "select t from Ticket t where t.dataHoraSaida is null "
                                        + "order by t.dataHoraEntrada", Ticket.class)
                        .getResultList());
    }

    @Override
    public List<Ticket> listarTodos() {
        return executar("Erro ao listar os tickets.", () ->
                entityManager.createQuery(
                                "select t from Ticket t order by t.dataHoraEntrada", Ticket.class)
                        .getResultList());
    }

    @Override
    public long contarSaidasCortesiaNoPeriodo(Periodo periodo) {
        return executar("Erro ao contar as cortesias.", () ->
                entityManager.createQuery(
                                "select count(t) from Ticket t "
                                        + "where t.saidaCortesia = true "
                                        + "and t.dataHoraSaida >= :inicio and t.dataHoraSaida < :fim",
                                Long.class)
                        .setParameter("inicio", periodo.getInicio())
                        .setParameter("fim", periodo.getFim())
                        .getSingleResult());
    }

    @Override
    public List<Ticket> listarSaidasCortesiaNoPeriodo(Periodo periodo) {
        return executar("Erro ao listar as cortesias do período.", () ->
                entityManager.createQuery(
                                "select t from Ticket t "
                                        + "where t.saidaCortesia = true "
                                        + "and t.dataHoraSaida >= :inicio and t.dataHoraSaida < :fim "
                                        + "order by t.dataHoraSaida",
                                Ticket.class)
                        .setParameter("inicio", periodo.getInicio())
                        .setParameter("fim", periodo.getFim())
                        .getResultList());
    }

    private <T> T executar(String mensagemErro, Supplier<T> operacao) {
        try {
            return operacao.get();
        } catch (PersistenceException e) {
            throw new PersistenciaException(mensagemErro, e);
        }
    }
}
