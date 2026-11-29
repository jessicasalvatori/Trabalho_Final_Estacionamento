package br.com.estacionamento;

import br.com.estacionamento.dominio.Ticket;
import br.com.estacionamento.dto.RelatorioDTO;
import br.com.estacionamento.persistencia.PagamentoRepository;
import br.com.estacionamento.persistencia.TicketRepository;
import br.com.estacionamento.service.RelatorioService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sobe a aplicação completa (Spring + JPA/Hibernate + H2 + schema.sql/data.sql)
 * e exercita os endpoints das cancelas e as telas. Cada teste é desfeito (rollback) ao final.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EstacionamentoApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private RelatorioService relatorioService;

    @Test
    void carregaAEstruturaEOsDadosIniciais() {
        assertTrue(ticketRepository.listarTodos().size() > 100);
        assertTrue(pagamentoRepository.listarTodos().size() > 50);
        assertTrue(ticketRepository.buscarAbertoPorPlaca("BRA2E19").isPresent());
        assertFalse(ticketRepository.listarAbertos().isEmpty());
    }

    @Test
    void cancelaDeEntradaEmiteTicketECancelaDeSaidaLiberaNaCortesia() throws Exception {

        MvcResult resultado = mvc.perform(post("/api/entrada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"int-1e23\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placa").value("INT1E23"))
                .andExpect(jsonPath("$.codigo").isNotEmpty())
                .andExpect(jsonPath("$.dataHoraEntrada").isNotEmpty())
                .andReturn();

        String json = resultado.getResponse().getContentAsString();
        String codigo = json.replaceAll(".*\"codigo\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/saida/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoTicket\": \"" + codigo + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.liberada").value(true))
                .andExpect(jsonPath("$.cortesia").value(true));

        Ticket ticket = ticketRepository.buscarPorCodigo(codigo).orElseThrow();
        assertFalse(ticket.isAberto());
        assertTrue(ticket.isSaidaCortesia());

        // o mesmo ticket não abre a cancela de novo
        mvc.perform(post("/api/saida/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoTicket\": \"" + codigo + "\"}"))
                .andExpect(jsonPath("$.liberada").value(false));
    }

    @Test
    void saidaPelaPlacaNegaSemPagamentoELiberaDepoisDoCaixa() throws Exception {

        mvc.perform(post("/api/saida/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"BRA2E19\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.liberada").value(false))
                .andExpect(jsonPath("$.valorDevido").value(15.0));

        String codigo = ticketRepository.buscarAbertoPorPlaca("BRA2E19").orElseThrow().getCodigo();

        mvc.perform(post("/caixa/pagar").param("codigo", codigo).param("forma", "PIX"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/caixa?codigo=*"));

        assertTrue(pagamentoRepository.buscarPorCodigoTicket(codigo).isPresent());

        mvc.perform(post("/api/saida/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"BRA2E19\"}"))
                .andExpect(jsonPath("$.liberada").value(true))
                .andExpect(jsonPath("$.pago").value(true));
    }

    @Test
    void apiRespondeErrosComJson() throws Exception {

        mvc.perform(post("/api/entrada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"XX\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").isNotEmpty());

        mvc.perform(post("/api/saida/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(get("/api/entrada/NAOEXISTE"))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/entrada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("isto não é json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void telasRenderizam() throws Exception {

        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/cancelas")).andExpect(status().isOk());

        mvc.perform(get("/caixa"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tickets em aberto")));

        String codigo = ticketRepository.buscarAbertoPorPlaca("XYZ9A87").orElseThrow().getCodigo();

        mvc.perform(get("/caixa").param("codigo", codigo))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("XYZ9A87")))
                .andExpect(content().string(containsString("R$ 24,00")));

        mvc.perform(get("/caixa").param("codigo", "NAOEXISTE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ticket não encontrado")));
    }

    // ------------------------------------------------------------------ módulo gerencial
    // Valores conferidos diretamente no data.sql com SQL (SUM/COUNT).

    @Test
    void relatorioMensalCalculadoNoBanco() {
        RelatorioDTO outubro = relatorioService.gerarRelatorioMensal(YearMonth.of(2026, 10));

        assertEquals(0, new BigDecimal("1569.00").compareTo(outubro.getTotalRecebido()));
        assertEquals(68, outubro.getQuantidadePagamentos());
        assertEquals(28, outubro.getQuantidadeCortesias());
        assertEquals(31, outubro.getDetalhamento().size());
    }

    @Test
    void relatorioDiarioCalculadoNoBanco() {
        LocalDate dia = LocalDate.of(2026, 10, 17);

        assertEquals(0, new BigDecimal("72.00").compareTo(relatorioService.totalRecebidoNoDia(dia)));
        assertEquals(3, relatorioService.quantidadeCortesiasNoDia(dia));
        assertEquals(0, BigDecimal.ZERO.compareTo(relatorioService.totalRecebidoNoMes(YearMonth.of(2026, 9))));
    }

    @Test
    void cortesiaRegistradaNaSaidaApareceNoRelatorioDoDia() throws Exception {
        long antes = relatorioService.quantidadeCortesiasNoDia(LocalDate.now());

        mvc.perform(post("/api/saida/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"ABC1D23\"}"))
                .andExpect(jsonPath("$.liberada").value(true));

        assertEquals(antes + 1, relatorioService.quantidadeCortesiasNoDia(LocalDate.now()));
    }

    @Test
    void telaGerencialRenderiza() throws Exception {

        mvc.perform(get("/gerencial"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Total recebido")));

        mvc.perform(get("/gerencial").param("tipo", "mes").param("mes", "2026-10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Outubro de 2026")))
                .andExpect(content().string(containsString("R$ 1.569,00")));

        mvc.perform(get("/gerencial").param("tipo", "dia").param("data", "2026-10-17"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("17/10/2026")))
                .andExpect(content().string(containsString("R$ 72,00")));

        mvc.perform(get("/gerencial").param("tipo", "dia").param("data", "17-10-2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Data inválida")));

        mvc.perform(get("/gerencial").param("tipo", "mes").param("mes", "2026-09"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nenhum pagamento ou cortesia no período")));
    }

    @Test
    void placaComTicketEmAbertoNaoRecebeOutro() throws Exception {
        mvc.perform(post("/api/entrada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"ABC1D23\"}"))
                .andExpect(status().isUnprocessableEntity());

        assertEquals(1, ticketRepository.listarAbertos().stream()
                .filter(t -> t.getPlaca().equals("ABC1D23")).count());
    }
}
