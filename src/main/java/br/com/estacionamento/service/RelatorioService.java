package br.com.estacionamento.service;

import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.dominio.Periodo;
import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.LinhaRelatorioDTO;
import br.com.estacionamento.dto.RelatorioDTO;
import br.com.estacionamento.persistencia.PagamentoRepository;
import br.com.estacionamento.persistencia.TicketRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

@Service
public class RelatorioService {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM (EEE)", PT_BR);

    private final PagamentoRepository pagamentoRepository;
    private final TicketRepository ticketRepository;

    public RelatorioService(PagamentoRepository pagamentoRepository, TicketRepository ticketRepository) {

        if (pagamentoRepository == null || ticketRepository == null) {
            throw new IllegalArgumentException("Os repositórios são obrigatórios.");
        }

        this.pagamentoRepository = pagamentoRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public BigDecimal totalRecebidoNoDia(LocalDate dia) {
        return pagamentoRepository.somarValoresNoPeriodo(Periodo.doDia(dia));
    }

    @Transactional(readOnly = true)
    public BigDecimal totalRecebidoNoMes(YearMonth mes) {
        return pagamentoRepository.somarValoresNoPeriodo(Periodo.doMes(mes));
    }

    @Transactional(readOnly = true)
    public long quantidadeCortesiasNoDia(LocalDate dia) {
        return ticketRepository.contarSaidasCortesiaNoPeriodo(Periodo.doDia(dia));
    }

    @Transactional(readOnly = true)
    public long quantidadeCortesiasNoMes(YearMonth mes) {
        return ticketRepository.contarSaidasCortesiaNoPeriodo(Periodo.doMes(mes));
    }

    @Transactional(readOnly = true)
    public RelatorioDTO gerarRelatorioDiario(LocalDate dia) {
        return gerar(Periodo.doDia(dia),
                instante -> instante.truncatedTo(ChronoUnit.HOURS),
                hora -> hora.format(FORMATO_HORA) + " às " + hora.plusHours(1).minusMinutes(1).format(FORMATO_HORA));
    }

    @Transactional(readOnly = true)
    public RelatorioDTO gerarRelatorioMensal(YearMonth mes) {
        return gerar(Periodo.doMes(mes),
                instante -> instante.toLocalDate().atStartOfDay(),
                dia -> dia.format(FORMATO_DIA));
    }

    private RelatorioDTO gerar(Periodo periodo,
                               Function<LocalDateTime, LocalDateTime> agrupador,
                               Function<LocalDateTime, String> rotulo) {

        BigDecimal total = pagamentoRepository.somarValoresNoPeriodo(periodo);
        long pagamentos = pagamentoRepository.contarNoPeriodo(periodo);
        long cortesias = ticketRepository.contarSaidasCortesiaNoPeriodo(periodo);

        Map<LocalDateTime, Acumulador> grupos = new TreeMap<>();

        for (Pagamento pagamento : pagamentoRepository.listarNoPeriodo(periodo)) {
            grupos.computeIfAbsent(agrupador.apply(pagamento.getDataHora()), k -> new Acumulador())
                    .somarPagamento(pagamento.getValor());
        }

        for (Ticket ticket : ticketRepository.listarSaidasCortesiaNoPeriodo(periodo)) {
            grupos.computeIfAbsent(agrupador.apply(ticket.getDataHoraSaida()), k -> new Acumulador())
                    .contarCortesia();
        }

        List<LinhaRelatorioDTO> linhas = new ArrayList<>();
        grupos.forEach((inicioGrupo, acumulador) -> linhas.add(new LinhaRelatorioDTO(
                rotulo.apply(inicioGrupo), acumulador.total, acumulador.pagamentos, acumulador.cortesias)));

        return new RelatorioDTO(periodo.getTipo().name(), periodo.getDescricao(),
                total, pagamentos, cortesias, linhas);
    }

    private static final class Acumulador {

        private BigDecimal total = BigDecimal.ZERO.setScale(2);
        private long pagamentos;
        private long cortesias;

        void somarPagamento(BigDecimal valor) {
            total = total.add(valor);
            pagamentos++;
        }

        void contarCortesia() {
            cortesias++;
        }
    }
}
