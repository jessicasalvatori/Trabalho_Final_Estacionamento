package br.com.estacionamento.dto;

import br.com.estacionamento.dominio.Ticket;

import java.time.LocalDateTime;

public class TicketDTO {

    private final String codigo;
    private final String placa;
    private final LocalDateTime dataHoraEntrada;

    public TicketDTO(String codigo, String placa, LocalDateTime dataHoraEntrada) {
        this.codigo = codigo;
        this.placa = placa;
        this.dataHoraEntrada = dataHoraEntrada;
    }

    public static TicketDTO de(Ticket ticket) {
        return new TicketDTO(ticket.getCodigo(), ticket.getPlaca(), ticket.getDataHoraEntrada());
    }

    public String getCodigo() {
        return codigo;
    }

    public String getPlaca() {
        return placa;
    }

    public LocalDateTime getDataHoraEntrada() {
        return dataHoraEntrada;
    }
}
