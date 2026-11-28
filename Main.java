import dominio.Ticket;
import service.TicketService;

import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        TicketService service =
                new TicketService();

        Ticket ticket =
                service.emitirTicket(
                        "001",
                        "ABC123"
                );

        LocalDateTime entrada =
                ticket.getDataHoraEntrada();

        System.out.println(
                "Código: " + ticket.getCodigo()
        );

        System.out.println(
                "Placa: " + ticket.getPlaca()
        );

        System.out.println(
                "Entrada: " + entrada
        );

        testarValor(
                service,
                ticket,
                entrada.plusMinutes(10),
                "10 minutos"
        );

        testarValor(
                service,
                ticket,
                entrada.plusMinutes(15),
                "15 minutos"
        );

        testarValor(
                service,
                ticket,
                entrada.plusMinutes(16),
                "16 minutos"
        );

        testarValor(
                service,
                ticket,
                entrada.plusMinutes(60),
                "60 minutos"
        );

        testarValor(
                service,
                ticket,
                entrada.plusMinutes(61),
                "61 minutos"
        );

        testarValor(
                service,
                ticket,
                entrada.plusMinutes(100),
                "100 minutos"
        );

        System.out.println();

        System.out.println(
                "Pode sair com 10 minutos e sem pagar? "
                        + service.validarSaida(
                                ticket,
                                entrada.plusMinutes(10)
                        )
        );

        System.out.println(
                "Pode sair com 20 minutos e sem pagar? "
                        + service.validarSaida(
                                ticket,
                                entrada.plusMinutes(20)
                        )
        );

        service.registrarPagamento(ticket);

        System.out.println(
                "Ticket pago: " + ticket.isPago()
        );

        System.out.println(
                "Pode sair depois de pagar? "
                        + service.validarSaida(
                                ticket,
                                entrada.plusMinutes(20)
                        )
        );
    }

    private static void testarValor(
            TicketService service,
            Ticket ticket,
            LocalDateTime horarioSaida,
            String descricao
    ) {

        double valor =
                service.consultarValor(
                        ticket,
                        horarioSaida
                );

        System.out.println(
                descricao + ": R$ " + valor
        );
    }
}