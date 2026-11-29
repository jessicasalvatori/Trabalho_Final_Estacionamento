package br.com.estacionamento.controller.web;

import br.com.estacionamento.dominio.FormaPagamento;
import br.com.estacionamento.dominio.Pagamento;
import br.com.estacionamento.excecao.EstacionamentoException;
import br.com.estacionamento.service.PagamentoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Locale;

@Controller
@RequestMapping("/caixa")
public class CaixaController {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final PagamentoService pagamentoService;

    public CaixaController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @GetMapping
    public String tela(@RequestParam(name = "codigo", required = false) String codigo, Model model) {

        LocalDateTime agora = LocalDateTime.now();

        model.addAttribute("formas", FormaPagamento.values());
        model.addAttribute("codigo", codigo);

        try {
            if (codigo != null && !codigo.isBlank()) {
                model.addAttribute("cobranca", pagamentoService.consultarCobranca(codigo.trim(), agora));
            }
        } catch (EstacionamentoException e) {
            model.addAttribute("erro", e.getMessage());
        }

        try {
            model.addAttribute("abertos", pagamentoService.listarTicketsEmAberto(agora));
        } catch (EstacionamentoException e) {
            model.addAttribute("erro", e.getMessage());
        }

        return "caixa";
    }

    @PostMapping("/pagar")
    public String pagar(@RequestParam("codigo") String codigo,
                        @RequestParam(name = "forma", required = false) String forma,
                        RedirectAttributes redirect) {

        try {
            Pagamento pagamento = pagamentoService.registrarPagamento(
                    codigo, converterForma(forma), LocalDateTime.now());

            redirect.addFlashAttribute("mensagem", String.format(PT_BR,
                    "Pagamento de R$ %.2f registrado (%s). Ticket liberado para saída.",
                    pagamento.getValor(), pagamento.getFormaPagamento().getDescricao()));

        } catch (EstacionamentoException e) {
            redirect.addFlashAttribute("erroPagamento", e.getMessage());
        }

        redirect.addAttribute("codigo", codigo);
        return "redirect:/caixa";
    }

    private FormaPagamento converterForma(String forma) {
        if (forma == null || forma.isBlank()) {
            return null; // o domínio informa "forma de pagamento obrigatória"
        }
        try {
            return FormaPagamento.valueOf(forma);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
