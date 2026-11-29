package br.com.estacionamento.dominio;

import br.com.estacionamento.excecao.RegraNegocioException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Entity
@Table(name = "ticket")
public class Ticket {

    public static final Duration TEMPO_CORTESIA = Duration.ofMinutes(15);
    public static final Duration TEMPO_VALOR_FIXO = Duration.ofHours(1);
    public static final BigDecimal VALOR_FIXO = new BigDecimal("15.00");
    public static final BigDecimal VALOR_HORA_EXTRA = new BigDecimal("4.50");

    private static final Pattern FORMATO_PLACA =
            Pattern.compile("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$");

    @Id
    @Column(name = "codigo", length = 20)
    private String codigo;

    @Column(name = "placa", nullable = false, length = 7)
    private String placa;

    @Column(name = "data_hora_entrada", nullable = false)
    private LocalDateTime dataHoraEntrada;

    @Column(name = "data_hora_saida")
    private LocalDateTime dataHoraSaida;

    @Column(name = "saida_cortesia", nullable = false)
    private boolean saidaCortesia;

    @OneToOne(mappedBy = "ticket", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Pagamento pagamento;

    protected Ticket() {
    }

    public Ticket(String codigo, String placa) {
        this(codigo, placa, LocalDateTime.now());
    }

    public Ticket(String codigo, String placa, LocalDateTime dataHoraEntrada) {

        if (codigo == null || codigo.isBlank()) {
            throw new RegraNegocioException("O código do ticket é obrigatório.");
        }

        if (dataHoraEntrada == null) {
            throw new RegraNegocioException("A data/hora de entrada é obrigatória.");
        }

        this.codigo = codigo.trim();
        this.placa = validarPlaca(placa);
        this.dataHoraEntrada = dataHoraEntrada;
        this.saidaCortesia = false;
    }

    public static String normalizarPlaca(String placa) {
        if (placa == null) {
            return null;
        }
        return placa.replace("-", "").replace(" ", "").trim().toUpperCase();
    }

    public static String validarPlaca(String placa) {

        String normalizada = normalizarPlaca(placa);

        if (normalizada == null || normalizada.isEmpty()) {
            throw new RegraNegocioException("A placa do veículo é obrigatória.");
        }

        if (!FORMATO_PLACA.matcher(normalizada).matches()) {
            throw new RegraNegocioException(
                    "Placa inválida: " + placa + ". Use o formato ABC1234 ou ABC1D23."
            );
        }

        return normalizada;
    }


    public Duration calcularPermanencia(LocalDateTime horario) {
        validarHorario(horario);
        return Duration.between(dataHoraEntrada, horario);
    }

    public boolean estaNaCortesia(LocalDateTime horario) {
        return calcularPermanencia(horario).compareTo(TEMPO_CORTESIA) <= 0;
    }

    public BigDecimal calcularValor(LocalDateTime horario) {

        Duration permanencia = calcularPermanencia(horario);

        if (permanencia.compareTo(TEMPO_CORTESIA) <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        if (permanencia.compareTo(TEMPO_VALOR_FIXO) <= 0) {
            return VALOR_FIXO;
        }

        Duration tempoExtra = permanencia.minus(TEMPO_VALOR_FIXO);

        long horasExtras = tempoExtra.toHours();

        if (!tempoExtra.minusHours(horasExtras).isZero()) {
            horasExtras++; // fração de hora conta como hora inteira
        }

        return VALOR_FIXO.add(VALOR_HORA_EXTRA.multiply(BigDecimal.valueOf(horasExtras)));
    }

    public BigDecimal calcularValorDevido(LocalDateTime horario) {
        if (isPago()) {
            return BigDecimal.ZERO.setScale(2);
        }
        return calcularValor(horario);
    }

    public Pagamento registrarPagamento(FormaPagamento formaPagamento, LocalDateTime horario) {

        if (!isAberto()) {
            throw new RegraNegocioException("Este ticket já foi utilizado para saída.");
        }

        if (isPago()) {
            throw new RegraNegocioException("Este ticket já foi pago.");
        }

        if (formaPagamento == null) {
            throw new RegraNegocioException("A forma de pagamento é obrigatória.");
        }

        BigDecimal valor = calcularValor(horario);

        if (valor.signum() <= 0) {
            throw new RegraNegocioException(
                    "Não é necessário pagamento: o ticket está no período de cortesia."
            );
        }

        this.pagamento = new Pagamento(this, valor, formaPagamento, horario);

        return pagamento;
    }

    public boolean podeSair(LocalDateTime horario) {
        validarHorario(horario);
        return isAberto() && (isPago() || estaNaCortesia(horario));
    }

    public void registrarSaida(LocalDateTime horario) {

        if (!isAberto()) {
            throw new RegraNegocioException("Este ticket já foi utilizado para saída.");
        }

        if (!podeSair(horario)) {
            throw new RegraNegocioException("Saída não permitida: pagamento pendente.");
        }

        this.saidaCortesia = !isPago();
        this.dataHoraSaida = horario;
    }

    private void validarHorario(LocalDateTime horario) {

        if (horario == null) {
            throw new RegraNegocioException("O horário não pode ser nulo.");
        }

        if (horario.isBefore(dataHoraEntrada)) {
            throw new RegraNegocioException("O horário não pode ser anterior à entrada.");
        }
    }


    public boolean isPago() {
        return pagamento != null;
    }

    public boolean isAberto() {
        return dataHoraSaida == null;
    }

    public boolean isSaidaCortesia() {
        return saidaCortesia;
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

    public LocalDateTime getDataHoraSaida() {
        return dataHoraSaida;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }
}
