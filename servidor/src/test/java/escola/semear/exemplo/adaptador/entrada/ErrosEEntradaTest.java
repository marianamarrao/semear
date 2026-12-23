package escola.semear.exemplo.adaptador.entrada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import escola.semear.exemplo.configuracao.ExemploConfiguracao;
import escola.semear.operacao.adaptador.entrada.RegistroDoPedidoFiltro;

@WebMvcTest(TurmaExemploController.class)
@Import(ExemploConfiguracao.class)
@ExtendWith(OutputCaptureExtension.class)
class ErrosEEntradaTest {

    private static final String MARCADO = "Aluno-Marcado-Exemplo";

    @Autowired
    private MockMvc mvc;

    private MvcResult enviar(String json) throws Exception {
        return mvc.perform(post("/teste/exemplo/turmas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn();
    }

    @Test
    @DisplayName("Entrada certa é aceita")
    void entradaCerta() throws Exception {
        assertThat(enviar("{\"nome\":\"Turma Exemplo\",\"ano\":2027}").getResponse().getStatus()).isEqualTo(201);
    }

    @Test
    @DisplayName("Campo a mais responde 400 e diz qual campo")
    void campoAMais() throws Exception {
        mvc.perform(post("/teste/exemplo/turmas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Turma Exemplo\",\"ano\":2027,\"extra\":\"" + MARCADO + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("ENTRADA_INVALIDA"))
                .andExpect(jsonPath("$.campos[0]").value("extra"))
                .andExpect(jsonPath("$.*", Matchers.not(Matchers.hasItem(MARCADO))));
    }

    @Test
    @DisplayName("Tipo errado responde 400 e diz qual campo, sem repetir o valor")
    void tipoErrado() throws Exception {
        MvcResult r = enviar("{\"nome\":\"Turma Exemplo\",\"ano\":\"" + MARCADO + "\"}");

        assertThat(r.getResponse().getStatus()).isEqualTo(400);
        assertThat(r.getResponse().getContentAsString()).contains("\"campos\":[\"ano\"]").doesNotContain(MARCADO);
    }

    @Test
    @DisplayName("Texto longo demais e campo faltando aparecem os dois")
    void doisCamposErrados() throws Exception {
        mvc.perform(post("/teste/exemplo/turmas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + "x".repeat(61) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("ENTRADA_INVALIDA"))
                .andExpect(jsonPath("$.campos", Matchers.contains("ano", "nome")));
    }

    @Test
    @DisplayName("Erro interno responde texto genérico, e o identificador acha a causa no registro")
    void erroInterno(CapturedOutput saida) throws Exception {
        MvcResult r = mvc.perform(get("/teste/exemplo/falha"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERRO_INTERNO"))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn();
        String id = r.getResponse().getHeader(RegistroDoPedidoFiltro.CABECALHO);

        assertThat(r.getResponse().getContentAsString()).contains("\"identificador\":\"" + id + "\"")
                .doesNotContain(MARCADO).doesNotContain("IllegalStateException");
        assertThat(saida.getOut()).contains("[" + id + "]").contains("erro interno tipo=IllegalStateException")
                .doesNotContain(MARCADO);
    }

    @Test
    @DisplayName("Recurso não encontrado e rota inexistente saem no mesmo formato")
    void naoEncontrado() throws Exception {
        mvc.perform(get("/teste/exemplo/turmas/2").header("X-Pessoa-Exemplo", "professora-exemplo"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NAO_ENCONTRADO"))
                .andExpect(jsonPath("$.identificador").isNotEmpty());
        mvc.perform(get("/teste/exemplo/turmas/abc").header("X-Pessoa-Exemplo", "professora-exemplo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0]").value("id"));
    }
}
