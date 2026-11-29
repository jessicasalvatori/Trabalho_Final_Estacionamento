package br.com.estacionamento.dto;

import java.math.BigDecimal;

public class SaidaDTO {

    private final boolean liberada;
    private final String mensagem;
    private final String codigoTicket;
    private final String placa;
    private final boolean cortesia;
    private final boolean pago;
    private final BigDecimal valorDevido;

    public SaidaDTO(boolean liberada, String mensagem, String codigoTicket,
                    String placa, boolean cortesia, boolean pago, BigDecimal valorDevido) {
        this.liberada = liberada;
        this.mensagem = mensagem;
        this.codigoTicket = codigoTicket;
        this.placa = placa;
        this.cortesia = cortesia;
        this.pago = pago;
        this.valorDevido = valorDevido;
    }

    public static SaidaDTO negada(String mensagem) {
        return new SaidaDTO(false, mensagem, null, null, false, false, BigDecimal.ZERO.setScale(2));
    }

    public boolean isLiberada() {
        return liberada;
    }

    public String getMensagem() {
        return mensagem;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public String getPlaca() {
        return placa;
    }

    public boolean isCortesia() {
        return cortesia;
    }

    public boolean isPago() {
        return pago;
    }

    public BigDecimal getValorDevido() {
        return valorDevido;
    }
}
