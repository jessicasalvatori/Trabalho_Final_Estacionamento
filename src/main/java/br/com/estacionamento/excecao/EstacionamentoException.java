package br.com.estacionamento.excecao;

public abstract class EstacionamentoException extends RuntimeException {

    protected EstacionamentoException(String mensagem) {
        super(mensagem);
    }

    protected EstacionamentoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
