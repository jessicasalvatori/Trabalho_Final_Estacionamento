package br.com.estacionamento.persistencia;

import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Periodo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Implementação em memória do PagamentoRepository, usada nos testes unitários. */
public class EmMemoriaPagamentoRepository implements PagamentoRepository {

    private final List<Pagamento> pagamentos = new ArrayList<>();

    @Override
    public void salvar(Pagamento pagamento) {
        if (pagamento == null) {
            throw new IllegalArgumentException("O pagamento não pode ser nulo.");
        }
        if (buscarPorCodigoTicket(pagamento.getCodigoTicket()).isPresent()) {
            throw new IllegalArgumentException("Já existe pagamento para esse ticket.");
        }
        pagamentos.add(pagamento);
    }

    @Override
    public Optional<Pagamento> buscarPorCodigoTicket(String codigoTicket) {
        return pagamentos.stream()
                .filter(p -> p.getCodigoTicket().equals(codigoTicket))
                .findFirst();
    }

    @Override
    public List<Pagamento> listarTodos() {
        return new ArrayList<>(pagamentos);
    }

    @Override
    public BigDecimal somarValoresNoPeriodo(Periodo periodo) {
        return listarNoPeriodo(periodo).stream()
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    @Override
    public long contarNoPeriodo(Periodo periodo) {
        return listarNoPeriodo(periodo).size();
    }

    @Override
    public List<Pagamento> listarNoPeriodo(Periodo periodo) {
        return pagamentos.stream()
                .filter(p -> periodo.contem(p.getDataHora()))
                .sorted(Comparator.comparing(Pagamento::getDataHora))
                .toList();
    }
}
