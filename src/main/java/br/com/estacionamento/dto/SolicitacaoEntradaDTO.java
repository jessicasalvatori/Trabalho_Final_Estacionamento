package br.com.estacionamento.dto;

public class SolicitacaoEntradaDTO {

    private String placa;

    public SolicitacaoEntradaDTO() {
    }

    public SolicitacaoEntradaDTO(String placa) {
        this.placa = placa;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }
}
