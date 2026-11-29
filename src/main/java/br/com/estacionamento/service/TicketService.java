package br.com.estacionamento.service;

import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.excecao.TicketNaoEncontradoException;
import br.com.estacionamento.persistencia.TicketRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class TicketService {

    private static final String ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO_CODIGO = 10;

    private final TicketRepository ticketRepository;
    private final SecureRandom random = new SecureRandom();

    public TicketService(TicketRepository ticketRepository) {

        if (ticketRepository == null) {
            throw new IllegalArgumentException("O repositório de tickets é obrigatório.");
        }

        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public Ticket emitirTicket(String placa) {

        String placaValidada = Ticket.validarPlaca(placa);

        if (ticketRepository.buscarAbertoPorPlaca(placaValidada).isPresent()) {
            throw new RegraNegocioException(
                    "Já existe um ticket em aberto para a placa " + placaValidada + "."
            );
        }

        Ticket ticket = new Ticket(gerarCodigoUnico(), placaValidada);

        ticketRepository.salvar(ticket);

        return ticket;
    }

    @Transactional(readOnly = true)
    public Ticket buscarPorCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new RegraNegocioException("O código do ticket é obrigatório.");
        }

        return ticketRepository.buscarPorCodigo(codigo.trim())
                .orElseThrow(() -> new TicketNaoEncontradoException(codigo.trim()));
    }

    private String gerarCodigoUnico() {

        String codigo;

        do {
            StringBuilder sb = new StringBuilder(TAMANHO_CODIGO);
            for (int i = 0; i < TAMANHO_CODIGO; i++) {
                sb.append(ALFABETO_CODIGO.charAt(random.nextInt(ALFABETO_CODIGO.length())));
            }
            codigo = sb.toString();
        } while (ticketRepository.existeCodigo(codigo));

        return codigo;
    }
}
