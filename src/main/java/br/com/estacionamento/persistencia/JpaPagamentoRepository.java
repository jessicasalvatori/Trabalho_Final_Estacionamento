package br.com.estacionamento.persistencia;

import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Periodo;
import br.com.estacionamento.excecao.PersistenciaException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Repository
public class JpaPagamentoRepository implements PagamentoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void salvar(Pagamento pagamento) {
        executar("Erro ao salvar o pagamento.", () -> {
            entityManager.persist(pagamento);
            entityManager.flush();
            return null;
        });
    }

    @Override
    public Optional<Pagamento> buscarPorCodigoTicket(String codigoTicket) {
        if (codigoTicket == null) {
            return Optional.empty();
        }
        return executar("Erro ao buscar o pagamento.", () ->
                entityManager.createQuery(
                                "select p from Pagamento p where p.ticket.codigo = :codigo",
                                Pagamento.class)
                        .setParameter("codigo", codigoTicket.trim())
                        .getResultStream()
                        .findFirst());
    }

    @Override
    public List<Pagamento> listarTodos() {
        return executar("Erro ao listar os pagamentos.", () ->
                entityManager.createQuery(
                                "select p from Pagamento p order by p.dataHora", Pagamento.class)
                        .getResultList());
    }

    @Override
    public BigDecimal somarValoresNoPeriodo(Periodo periodo) {
        BigDecimal soma = executar("Erro ao somar os pagamentos.", () ->
                entityManager.createQuery(
                                "select sum(p.valor) from Pagamento p "
                                        + "where p.dataHora >= :inicio and p.dataHora < :fim",
                                BigDecimal.class)
                        .setParameter("inicio", periodo.getInicio())
                        .setParameter("fim", periodo.getFim())
                        .getSingleResult());
        return soma == null ? BigDecimal.ZERO.setScale(2) : soma;
    }

    @Override
    public long contarNoPeriodo(Periodo periodo) {
        return executar("Erro ao contar os pagamentos.", () ->
                entityManager.createQuery(
                                "select count(p) from Pagamento p "
                                        + "where p.dataHora >= :inicio and p.dataHora < :fim",
                                Long.class)
                        .setParameter("inicio", periodo.getInicio())
                        .setParameter("fim", periodo.getFim())
                        .getSingleResult());
    }

    @Override
    public List<Pagamento> listarNoPeriodo(Periodo periodo) {
        return executar("Erro ao listar os pagamentos do período.", () ->
                entityManager.createQuery(
                                "select p from Pagamento p "
                                        + "where p.dataHora >= :inicio and p.dataHora < :fim "
                                        + "order by p.dataHora",
                                Pagamento.class)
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
