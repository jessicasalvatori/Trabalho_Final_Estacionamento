package br.com.estacionamento.dominio;

import br.com.estacionamento.excecao.RegraNegocioException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Periodo {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public enum Tipo { DIA, MES }

    private final Tipo tipo;
    private final LocalDateTime inicio;
    private final LocalDateTime fim;
    private final String descricao;

    private Periodo(Tipo tipo, LocalDateTime inicio, LocalDateTime fim, String descricao) {
        this.tipo = tipo;
        this.inicio = inicio;
        this.fim = fim;
        this.descricao = descricao;
    }

    public static Periodo doDia(LocalDate dia) {

        if (dia == null) {
            throw new RegraNegocioException("Informe o dia da consulta.");
        }

        String descricao = dia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy (EEEE)", PT_BR));

        return new Periodo(Tipo.DIA, dia.atStartOfDay(), dia.plusDays(1).atStartOfDay(), descricao);
    }

    public static Periodo doMes(YearMonth mes) {

        if (mes == null) {
            throw new RegraNegocioException("Informe o mês da consulta.");
        }

        String nome = mes.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PT_BR));
        String descricao = Character.toUpperCase(nome.charAt(0)) + nome.substring(1);

        return new Periodo(Tipo.MES, mes.atDay(1).atStartOfDay(),
                mes.plusMonths(1).atDay(1).atStartOfDay(), descricao);
    }

    public boolean contem(LocalDateTime instante) {
        return instante != null && !instante.isBefore(inicio) && instante.isBefore(fim);
    }

    public Tipo getTipo() {
        return tipo;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public String getDescricao() {
        return descricao;
    }
}
