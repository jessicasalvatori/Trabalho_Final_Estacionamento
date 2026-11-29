package br.com.estacionamento.dto;

import java.math.BigDecimal;

public class LinhaRelatorioDTO {

    private final String rotulo;
    private final BigDecimal totalRecebido;
    private final long quantidadePagamentos;
    private final long quantidadeCortesias;

    public LinhaRelatorioDTO(String rotulo, BigDecimal totalRecebido,
                             long quantidadePagamentos, long quantidadeCortesias) {
        this.rotulo = rotulo;
        this.totalRecebido = totalRecebido;
        this.quantidadePagamentos = quantidadePagamentos;
        this.quantidadeCortesias = quantidadeCortesias;
    }

    public String getRotulo() {
        return rotulo;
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
}
