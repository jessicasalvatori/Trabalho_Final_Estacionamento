package dominio;

import java.time.Duration;
import java.time.LocalDateTime;

public class Ticket {

    private String codigo;
    private String placa;
    private LocalDateTime dataHoraEntrada;
    private boolean pago;

    public Ticket(String codigo, String placa) {
        this.codigo = codigo;
        this.placa = placa;
        this.dataHoraEntrada = LocalDateTime.now();
        this.pago = false;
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

    public boolean isPago() {
        return pago;
    }

    public boolean estaNaCortesia(LocalDateTime horarioSaida) {

        validarHorarioSaida(horarioSaida);

        LocalDateTime limiteCortesia =
                dataHoraEntrada.plusMinutes(15);

        return !horarioSaida.isAfter(limiteCortesia);
    }

    public double calcularValor(LocalDateTime horarioSaida) {

        validarHorarioSaida(horarioSaida);

        Duration permanencia =
                Duration.between(dataHoraEntrada, horarioSaida);

        // Até 15 minutos: cortesia
        if (estaNaCortesia(horarioSaida)) {
            return 0.00;
        }

        // Acima de 15 min até 1 hora
        if (permanencia.compareTo(Duration.ofHours(1)) <= 0) {
            return 15.00;
        }

        // Acima de 1 hora
        Duration tempoExtra =
                permanencia.minusHours(1);

        double horasExtras =
                tempoExtra.toMinutes() / 60.0;

        return 15.00
                + Math.ceil(horasExtras) * 4.50;
    }

    public void registrarPagamento() {
        this.pago = true;
    }

    public boolean podeSair(LocalDateTime horarioSaida) {

        validarHorarioSaida(horarioSaida);

        return estaNaCortesia(horarioSaida) || pago;
    }

    private void validarHorarioSaida(LocalDateTime horarioSaida) {

        if (horarioSaida == null) {
            throw new IllegalArgumentException(
                    "O horário de saída não pode ser nulo."
            );
        }

        if (horarioSaida.isBefore(dataHoraEntrada)) {
            throw new IllegalArgumentException(
                    "A saída não pode ser anterior à entrada."
            );
        }
    }
}