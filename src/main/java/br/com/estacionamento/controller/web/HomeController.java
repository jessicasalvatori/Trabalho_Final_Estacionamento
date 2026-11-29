package br.com.estacionamento.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    /** Página de demonstração que simula as cancelas chamando a API REST. */
    @GetMapping("/cancelas")
    public String cancelas() {
        return "cancelas";
    }
}
