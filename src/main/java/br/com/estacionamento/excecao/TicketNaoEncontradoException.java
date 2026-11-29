package br.com.estacionamento.excecao;

public class TicketNaoEncontradoException extends EstacionamentoException {

    public TicketNaoEncontradoException(String codigo) {
        super("Ticket não encontrado: " + codigo);
    }
}
