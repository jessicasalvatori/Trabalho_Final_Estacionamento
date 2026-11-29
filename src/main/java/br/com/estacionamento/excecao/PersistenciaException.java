package br.com.estacionamento.excecao;

public class PersistenciaException extends EstacionamentoException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
