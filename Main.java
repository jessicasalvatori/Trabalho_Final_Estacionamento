import dominio.Ticket;

public class Main { 

    public static void main(String[] args) {

        Ticket ticket1 = new Ticket("001", "ABC123");
        Ticket ticket2 = new Ticket("002", "ABC456");

        
        System.out.println(ticket1.getCodigo());
        System.out.println(ticket1.getPlaca());
        System.out.println(ticket1.getDataHoraEntrada());

        System.out.println(ticket2.getCodigo());
        System.out.println(ticket2.getPlaca());
        System.out.println(ticket2.getDataHoraEntrada());

  
        System.out.println(ticket1.valorPagamento(ticket1.getDataHoraEntrada().plusMinutes(10)));
        System.out.println(ticket1.valorPagamento(ticket1.getDataHoraEntrada().plusMinutes(60)));
        System.out.println(ticket1.valorPagamento(ticket1.getDataHoraEntrada().plusMinutes(62)));
        System.out.println(ticket1.valorPagamento(ticket1.getDataHoraEntrada().plusMinutes(100)));


        System.out.println(ticket1.isPago()); // false

        ticket1.registrarPagamento();

        System.out.println(ticket1.isPago()); // true
 }
}

