package br.com.estacionamento.dto;

public class SolicitacaoSaidaDTO {

    private String codigoTicket;
    private String placa;

    public SolicitacaoSaidaDTO() {
    }

    public SolicitacaoSaidaDTO(String codigoTicket, String placa) {
        this.codigoTicket = codigoTicket;
        this.placa = placa;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public void setCodigoTicket(String codigoTicket) {
        this.codigoTicket = codigoTicket;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }
}
