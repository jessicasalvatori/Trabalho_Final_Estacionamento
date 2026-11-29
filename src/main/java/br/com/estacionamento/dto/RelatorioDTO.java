package br.com.estacionamento.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class RelatorioDTO {

    private final String tipo;
    private final String periodo;
    private final BigDecimal totalRecebido;
    private final long quantidadePagamentos;
    private final long quantidadeCortesias;
    private final List<LinhaRelatorioDTO> detalhamento;

    public RelatorioDTO(String tipo, String periodo, BigDecimal totalRecebido,
                        long quantidadePagamentos, long quantidadeCortesias,
                        List<LinhaRelatorioDTO> detalhamento) {
        this.tipo = tipo;
        this.periodo = periodo;
        this.totalRecebido = totalRecebido;
        this.quantidadePagamentos = quantidadePagamentos;
        this.quantidadeCortesias = quantidadeCortesias;
        this.detalhamento = List.copyOf(detalhamento);
    }

    public String getTipo() {
        return tipo;
    }

    public String getPeriodo() {
        return periodo;
    }

    public BigDecimal getTotalRecebido() {
        return totalRecebido;
    }

    public long getQuantidadePagamentos() {
        return quantidadePagamentos;
    }

    public long getQuantidadeCortesias() {
        return quantidadeCortesias;
    }

    public BigDecimal getTicketMedio() {
        if (quantidadePagamentos == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return totalRecebido.divide(BigDecimal.valueOf(quantidadePagamentos), 2, RoundingMode.HALF_UP);
    }

    public List<LinhaRelatorioDTO> getDetalhamento() {
        return detalhamento;
    }

    public boolean isVazio() {
        return quantidadePagamentos == 0 && quantidadeCortesias == 0;
    }
}
