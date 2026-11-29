package br.com.estacionamento.controller.api;

import br.com.estacionamento.dto.ErroDTO;
import br.com.estacionamento.excecao.PersistenciaException;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.excecao.TicketNaoEncontradoException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
public class ApiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroDTO> tratarRegraNegocio(RegraNegocioException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErroDTO(e.getMessage()));
    }

    @ExceptionHandler(TicketNaoEncontradoException.class)
    public ResponseEntity<ErroDTO> tratarNaoEncontrado(TicketNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroDTO(e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroDTO> tratarJsonInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(new ErroDTO("Corpo da requisição inválido."));
    }

    @ExceptionHandler(PersistenciaException.class)
    public ResponseEntity<ErroDTO> tratarPersistencia(PersistenciaException e) {
        LOG.error("Falha de persistência", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroDTO("Não foi possível acessar a base de dados."));
    }
}
