package escola.semear.exemplo.adaptador.entrada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import escola.semear.exemplo.configuracao.ExemploConfiguracao;

@WebMvcTest(TurmaExemploController.class)
@Import(ExemploConfiguracao.class)
class TurmaExemploControllerTest {

    private static final String PESSOA = "X-Pessoa-Exemplo";

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("Turma alcançada responde 200")
    void alcancada() throws Exception {
        mvc.perform(get("/teste/exemplo/turmas/1").header(PESSOA, "professora-exemplo")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Turma que não existe e turma não alcançada respondem igual, com 404")
    void inexistenteENaoAlcancadaIguais() throws Exception {
        String inexistente = mvc.perform(get("/teste/exemplo/turmas/99").header(PESSOA, "professora-exemplo"))
                .andExpect(status().isNotFound()).andReturn().getResponse().getContentAsString();
        String naoAlcancada = mvc.perform(get("/teste/exemplo/turmas/2").header(PESSOA, "professora-exemplo"))
                .andExpect(status().isNotFound()).andReturn().getResponse().getContentAsString();

        // O identificador muda a cada pedido; o resto da resposta tem de ser igual.
        assertThat(semIdentificador(naoAlcancada)).isEqualTo(semIdentificador(inexistente));
    }

    private static String semIdentificador(String json) {
        return json.replaceAll("\"identificador\":\"[^\"]*\"", "");
    }
}
