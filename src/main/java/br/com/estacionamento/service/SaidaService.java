package br.com.estacionamento.service;

import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.SaidaDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.persistencia.TicketRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SaidaService {

    private final TicketRepository ticketRepository;

    public SaidaService(TicketRepository ticketRepository) {

        if (ticketRepository == null) {
            throw new IllegalArgumentException("O repositório de tickets é obrigatório.");
        }

        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public SaidaDTO validarSaida(String codigoTicket, String placa, LocalDateTime horarioSaida) {

        boolean possuiCodigo = codigoTicket != null && !codigoTicket.isBlank();
        boolean possuiPlaca = placa != null && !placa.isBlank();

        if (possuiCodigo == possuiPlaca) {
            throw new RegraNegocioException("Informe somente o código do ticket ou a placa.");
        }

        if (possuiCodigo) {
            return validarSaidaPorCodigo(codigoTicket, horarioSaida);
        }

        return validarSaidaPorPlaca(placa, horarioSaida);
    }

    @Transactional
    public SaidaDTO validarSaidaPorCodigo(String codigoTicket, LocalDateTime horarioSaida) {

        if (codigoTicket == null || codigoTicket.isBlank()) {
            throw new RegraNegocioException("O código do ticket é obrigatório.");
        }

        Optional<Ticket> ticket = ticketRepository.buscarPorCodigo(codigoTicket.trim());

        if (ticket.isEmpty()) {
            return SaidaDTO.negada("Saída negada: ticket não encontrado.");
        }

        return avaliarSaida(ticket.get(), horarioSaida);
    }

    @Transactional
    public SaidaDTO validarSaidaPorPlaca(String placa, LocalDateTime horarioSaida) {

        if (placa == null || placa.isBlank()) {
            throw new RegraNegocioException("A placa do veículo é obrigatória.");
        }

        Optional<Ticket> ticket = ticketRepository.buscarAbertoPorPlaca(Ticket.normalizarPlaca(placa));

        if (ticket.isEmpty()) {
            return SaidaDTO.negada("Saída negada: nenhum ticket em aberto para a placa informada.");
        }

        return avaliarSaida(ticket.get(), horarioSaida);
    }

    private SaidaDTO avaliarSaida(Ticket ticket, LocalDateTime horarioSaida) {

        if (horarioSaida == null) {
            throw new RegraNegocioException("O horário de saída é obrigatório.");
        }

        if (!ticket.isAberto()) {
            return new SaidaDTO(false, "Saída negada: ticket já utilizado.",
                    ticket.getCodigo(), ticket.getPlaca(), ticket.isSaidaCortesia(),
                    ticket.isPago(), BigDecimal.ZERO.setScale(2));
        }

        boolean pago = ticket.isPago();
        boolean cortesia = !pago && ticket.estaNaCortesia(horarioSaida);

        if (!ticket.podeSair(horarioSaida)) {
            return new SaidaDTO(false, "Saída negada: pagamento pendente.",
                    ticket.getCodigo(), ticket.getPlaca(), false, false,
                    ticket.calcularValorDevido(horarioSaida));
        }

        ticket.registrarSaida(horarioSaida);
        ticketRepository.atualizar(ticket);

        String mensagem = cortesia
                ? "Saída liberada: veículo dentro do período de cortesia."
                : "Saída liberada: pagamento confirmado.";

        return new SaidaDTO(true, mensagem, ticket.getCodigo(), ticket.getPlaca(),
                cortesia, pago, BigDecimal.ZERO.setScale(2));
    }
}
