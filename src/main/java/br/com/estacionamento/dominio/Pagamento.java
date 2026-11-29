package br.com.estacionamento.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "ticket_codigo", nullable = false, unique = true)
    private Ticket ticket;

    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamento formaPagamento;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    /** Exigido pelo JPA. */
    protected Pagamento() {
    }

    Pagamento(Ticket ticket, BigDecimal valor, FormaPagamento formaPagamento, LocalDateTime dataHora) {
        this.ticket = ticket;
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.dataHora = dataHora;
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public String getCodigoTicket() {
        return ticket.getCodigo();
    }

    public BigDecimal getValor() {
        return valor;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }
}
