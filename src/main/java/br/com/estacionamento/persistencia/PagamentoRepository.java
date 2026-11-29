package br.com.estacionamento.persistencia;

import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Periodo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PagamentoRepository {

    void salvar(Pagamento pagamento);

    Optional<Pagamento> buscarPorCodigoTicket(String codigoTicket);

    List<Pagamento> listarTodos();

    BigDecimal somarValoresNoPeriodo(Periodo periodo);

    long contarNoPeriodo(Periodo periodo);

    List<Pagamento> listarNoPeriodo(Periodo periodo);
}
