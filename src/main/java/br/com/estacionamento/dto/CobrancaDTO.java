package br.com.estacionamento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CobrancaDTO {

    private final String codigoTicket;
    private final String placa;
    private final LocalDateTime dataHoraEntrada;
    private final LocalDateTime dataHoraConsulta;
    private final long minutosPermanencia;
    private final boolean cortesia;
    private final boolean pago;
    private final boolean aberto;
    private final BigDecimal valorDevido;

    public CobrancaDTO(String codigoTicket, String placa, LocalDateTime dataHoraEntrada,
                       LocalDateTime dataHoraConsulta, long minutosPermanencia, boolean cortesia,
                       boolean pago, boolean aberto, BigDecimal valorDevido) {
        this.codigoTicket = codigoTicket;
        this.placa = placa;
        this.dataHoraEntrada = dataHoraEntrada;
        this.dataHoraConsulta = dataHoraConsulta;
        this.minutosPermanencia = minutosPermanencia;
        this.cortesia = cortesia;
        this.pago = pago;
        this.aberto = aberto;
        this.valorDevido = valorDevido;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public String getPlaca() {
        return placa;
    }

    public LocalDateTime getDataHoraEntrada() {
        return dataHoraEntrada;
    }

    public LocalDateTime getDataHoraConsulta() {
        return dataHoraConsulta;
    }

    public long getMinutosPermanencia() {
        return minutosPermanencia;
    }

    public String getPermanenciaFormatada() {
        long horas = minutosPermanencia / 60;
        long minutos = minutosPermanencia % 60;
        return horas > 0 ? horas + "h " + minutos + "min" : minutos + "min";
    }

    public boolean isCortesia() {
        return cortesia;
    }

    public boolean isPago() {
        return pago;
    }

    public boolean isAberto() {
        return aberto;
    }

    public BigDecimal getValorDevido() {
        return valorDevido;
    }

    public boolean isPodePagar() {
        return aberto && !pago && valorDevido.signum() > 0;
    }
}
