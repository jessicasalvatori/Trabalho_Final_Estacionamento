package br.com.estacionamento.controller.api;

import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.SolicitacaoEntradaDTO;
import br.com.estacionamento.dto.TicketDTO;
import br.com.estacionamento.excecao.RegraNegocioException;
import br.com.estacionamento.service.TicketService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entrada")
public class EntradaController {

    private final TicketService ticketService;

    public EntradaController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketDTO> emitirTicket(@RequestBody(required = false) SolicitacaoEntradaDTO solicitacao) {

        if (solicitacao == null) {
            throw new RegraNegocioException("A solicitação de entrada é obrigatória.");
        }

        Ticket ticket = ticketService.emitirTicket(solicitacao.getPlaca());

        return ResponseEntity.status(HttpStatus.CREATED).body(TicketDTO.de(ticket));
    }

    @GetMapping("/{codigo}")
    public TicketDTO consultarTicket(@PathVariable String codigo) {
        return TicketDTO.de(ticketService.buscarPorCodigo(codigo));
    }
}
