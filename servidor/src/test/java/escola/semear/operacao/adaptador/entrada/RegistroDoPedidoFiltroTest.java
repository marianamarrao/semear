package escola.semear.operacao.adaptador.entrada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SaudeController.class)
@ExtendWith(OutputCaptureExtension.class)
class RegistroDoPedidoFiltroTest {

    private static final String ID_DO_NAVEGADOR = "id-marcado-pelo-navegador";
    private static final String VALOR_MARCADO = "Aluno-Marcado-Exemplo";
    private static final String IP_MARCADO = "203.0.113.77";
    private static final String IP_DO_PROXY_MARCADO = "198.51.100.99";

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("Toda resposta traz um identificador novo, e a linha do pedido no registro leva o mesmo")
    void identificadorNaRespostaENoRegistro(CapturedOutput saida) throws Exception {
        String id = mvc.perform(get("/health"))
                .andExpect(header().exists(RegistroDoPedidoFiltro.CABECALHO))
                .andReturn().getResponse().getHeader(RegistroDoPedidoFiltro.CABECALHO);

        assertThat(id).matches("[0-9a-f-]{36}");
        assertThat(saida.getOut()).contains("[" + id + "]").contains("metodo=GET rota=/health resposta=200");
    }

    @Test
    @DisplayName("O identificador vindo do navegador é ignorado")
    void ignoraIdentificadorDoNavegador(CapturedOutput saida) throws Exception {
        String id = mvc.perform(get("/health").header(RegistroDoPedidoFiltro.CABECALHO, ID_DO_NAVEGADOR))
                .andReturn().getResponse().getHeader(RegistroDoPedidoFiltro.CABECALHO);

        assertThat(id).isNotEqualTo(ID_DO_NAVEGADOR);
        assertThat(saida.getOut()).doesNotContain(ID_DO_NAVEGADOR);
    }

    @Test
    @DisplayName("O registro não guarda parâmetros, corpo, cabeçalhos nem endereço de internet")
    void registroSemDadoDaPessoa(CapturedOutput saida) throws Exception {
        mvc.perform(get("/health")
                .queryParam("nome", VALOR_MARCADO)
                .header("X-Forwarded-For", IP_DO_PROXY_MARCADO)
                .header("User-Agent", VALOR_MARCADO)
                .content(VALOR_MARCADO)
                .with(r -> {
                    r.setRemoteAddr(IP_MARCADO);
                    return r;
                }));
        mvc.perform(get("/rota-que-nao-existe/" + VALOR_MARCADO));

        assertThat(saida.getOut())
                .contains("rota=/health")
                .contains("resposta=404")
                .doesNotContain(VALOR_MARCADO)
                .doesNotContain(IP_MARCADO)
                .doesNotContain(IP_DO_PROXY_MARCADO);
    }

    @Test
    @DisplayName("Método fora da lista aparece só como OUTRO")
    void metodoDesconhecido(CapturedOutput saida) throws Exception {
        mvc.perform(request(HttpMethod.valueOf("MARCADO"), "/health"));

        assertThat(saida.getOut()).contains("metodo=OUTRO").contains("resposta=405").doesNotContain("MARCADO");
    }
}
