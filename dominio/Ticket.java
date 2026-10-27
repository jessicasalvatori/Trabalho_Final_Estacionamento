package dominio;

import java.time.LocalDateTime;
import java.time.Duration;


public class Ticket{
    private String codigo;
    private String placa;
    private LocalDateTime dataHoraEntrada;
    private boolean pago = false;
    

    public Ticket (String codigo, String placa){
        this.codigo = codigo;
        this.placa = placa;
        this.dataHoraEntrada = LocalDateTime.now();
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

    public boolean estaNaCortesia(LocalDateTime horarioSaida) {
        LocalDateTime limiteCortesia =
            dataHoraEntrada.plusMinutes(15);

        return !horarioSaida.isBefore(dataHoraEntrada)
            && !horarioSaida.isAfter(limiteCortesia);
    }

    public double valorPagamento(LocalDateTime horarioSaida) {
        if (horarioSaida.isBefore(dataHoraEntrada)) {
            throw new IllegalArgumentException(
                "A saída não pode ser anterior à entrada."
            );
        }

        Duration permanencia = Duration.between(
            dataHoraEntrada, horarioSaida
        );

        if (estaNaCortesia(horarioSaida)) {
            return 0.00;
        }

        if (permanencia.compareTo(Duration.ofHours(1)) <= 0) {
            return 15.00;
        }

        Duration tempoExtra = permanencia.minusHours(1);

        double horasExtras =
            tempoExtra.toNanos() / 3_600_000_000_000.0;

        return 15.00 + Math.ceil(horasExtras) * 4.50;
    }

    public void registrarPagamento() {
    this.pago = true;
}

public boolean isPago() {
    return pago;
}
}


