package br.com.estacionamento.controller.api;

import br.com.estacionamento.dto.SaidaDTO;
import br.com.estacionamento.dto.SolicitacaoSaidaDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.service.SaidaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/saida")
public class SaidaController {

    private final SaidaService saidaService;

    public SaidaController(SaidaService saidaService) {
        this.saidaService = saidaService;
    }

    @PostMapping("/validar")
    public ResponseEntity<SaidaDTO> validarSaida(@RequestBody(required = false) SolicitacaoSaidaDTO solicitacao) {

        if (solicitacao == null) {
            throw new RegraNegocioException("A solicitação de saída é obrigatória.");
        }

        SaidaDTO resposta = saidaService.validarSaida(
                solicitacao.getCodigoTicket(),
                solicitacao.getPlaca(),
                LocalDateTime.now()
        );

        return ResponseEntity.ok(resposta);
    }
}
