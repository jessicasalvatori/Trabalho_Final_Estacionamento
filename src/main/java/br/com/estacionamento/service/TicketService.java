package service;

import dominio.Ticket;

import java.time.LocalDateTime;

public class TicketService {

    public Ticket emitirTicket(String codigo, String placa) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "O código do ticket é obrigatório."
            );
        }

        if (placa == null || placa.isBlank()) {
            throw new IllegalArgumentException(
                    "A placa do veículo é obrigatória."
            );
        }

        return new Ticket(codigo, placa);
    }

    public double consultarValor(
            Ticket ticket,
            LocalDateTime horarioSaida
    ) {
        validarTicket(ticket);

        return ticket.calcularValor(horarioSaida);
    }

    public void registrarPagamento(Ticket ticket) {

        validarTicket(ticket);

        ticket.registrarPagamento();
    }

    public boolean validarSaida(
            Ticket ticket,
            LocalDateTime horarioSaida
    ) {
        validarTicket(ticket);

        return ticket.podeSair(horarioSaida);
    }

    private void validarTicket(Ticket ticket) {

        if (ticket == null) {
            throw new IllegalArgumentException(
                    "O ticket não pode ser nulo."
            );
        }
    }
}