package br.com.estacionamento.service;

import br.com.estacionamento.dominio.FormaPagamento;
import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.CobrancaDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.excecao.TicketNaoEncontradoException;
import br.com.estacionamento.persistencia.PagamentoRepository;
import br.com.estacionamento.persistencia.TicketRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PagamentoService {

    private final TicketRepository ticketRepository;
    private final PagamentoRepository pagamentoRepository;

    public PagamentoService(TicketRepository ticketRepository,
                            PagamentoRepository pagamentoRepository) {

        if (ticketRepository == null || pagamentoRepository == null) {
            throw new IllegalArgumentException("Os repositórios são obrigatórios.");
        }

        this.ticketRepository = ticketRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional(readOnly = true)
    public BigDecimal consultarValorDevido(String codigoTicket, LocalDateTime horario) {

        Ticket ticket = buscarTicket(codigoTicket);

        if (!ticket.isAberto()) {
            return BigDecimal.ZERO.setScale(2);
        }

        return ticket.calcularValorDevido(horario);
    }

    @Transactional(readOnly = true)
    public CobrancaDTO consultarCobranca(String codigoTicket, LocalDateTime horario) {
        return montarCobranca(buscarTicket(codigoTicket), horario);
    }

    @Transactional(readOnly = true)
    public List<CobrancaDTO> listarTicketsEmAberto(LocalDateTime horario) {
        return ticketRepository.listarAbertos().stream()
                .filter(ticket -> !horario.isBefore(ticket.getDataHoraEntrada()))
                .map(ticket -> montarCobranca(ticket, horario))
                .toList();
    }

    private CobrancaDTO montarCobranca(Ticket ticket, LocalDateTime horario) {

        LocalDateTime referencia = ticket.isAberto() ? horario : ticket.getDataHoraSaida();

        boolean cortesia = ticket.isAberto()
                ? !ticket.isPago() && ticket.estaNaCortesia(referencia)
                : ticket.isSaidaCortesia();

        BigDecimal valorDevido = ticket.isAberto()
                ? ticket.calcularValorDevido(referencia)
                : BigDecimal.ZERO.setScale(2);

        return new CobrancaDTO(
                ticket.getCodigo(),
                ticket.getPlaca(),
                ticket.getDataHoraEntrada(),
                referencia,
                ticket.calcularPermanencia(referencia).toMinutes(),
                cortesia,
                ticket.isPago(),
                ticket.isAberto(),
                valorDevido
        );
    }

    @Transactional(readOnly = true)
    public boolean verificarSeEstaPago(String codigoTicket) {
        return buscarTicket(codigoTicket).isPago();
    }

    @Transactional
    public Pagamento registrarPagamento(String codigoTicket,
                                        FormaPagamento formaPagamento,
                                        LocalDateTime horario) {

        Ticket ticket = buscarTicket(codigoTicket);

        Pagamento pagamento = ticket.registrarPagamento(formaPagamento, horario);

        pagamentoRepository.salvar(pagamento);
        ticketRepository.atualizar(ticket);

        return pagamento;
    }

    private Ticket buscarTicket(String codigoTicket) {

        if (codigoTicket == null || codigoTicket.isBlank()) {
            throw new RegraNegocioException("O código do ticket é obrigatório.");
        }

        return ticketRepository.buscarPorCodigo(codigoTicket.trim())
                .orElseThrow(() -> new TicketNaoEncontradoException(codigoTicket.trim()));
    }
}
