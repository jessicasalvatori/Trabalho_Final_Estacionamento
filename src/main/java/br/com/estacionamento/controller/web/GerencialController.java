package br.com.estacionamento.controller.web;

import br.com.estacionamento.excecao.EstacionamentoException;
import br.com.estacionamento.service.RelatorioService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/gerencial")
public class GerencialController {

    private final RelatorioService relatorioService;

    public GerencialController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping
    public String tela(@RequestParam(name = "tipo", required = false, defaultValue = "dia") String tipo,
                       @RequestParam(name = "data", required = false) String data,
                       @RequestParam(name = "mes", required = false) String mes,
                       Model model) {

        boolean mensal = "mes".equalsIgnoreCase(tipo);

        String dataSelecionada = (data == null || data.isBlank()) ? LocalDate.now().toString() : data.trim();
        String mesSelecionado = (mes == null || mes.isBlank()) ? YearMonth.now().toString() : mes.trim();

        model.addAttribute("tipo", mensal ? "mes" : "dia");
        model.addAttribute("data", dataSelecionada);
        model.addAttribute("mes", mesSelecionado);

        try {
            if (mensal) {
                model.addAttribute("relatorio",
                        relatorioService.gerarRelatorioMensal(YearMonth.parse(mesSelecionado)));
            } else {
                model.addAttribute("relatorio",
                        relatorioService.gerarRelatorioDiario(LocalDate.parse(dataSelecionada)));
            }
        } catch (DateTimeParseException e) {
            model.addAttribute("erro", mensal
                    ? "Mês inválido. Use o formato AAAA-MM."
                    : "Data inválida. Use o formato AAAA-MM-DD.");
        } catch (EstacionamentoException e) {
            model.addAttribute("erro", e.getMessage());
        }

        return "gerencial";
    }
}
