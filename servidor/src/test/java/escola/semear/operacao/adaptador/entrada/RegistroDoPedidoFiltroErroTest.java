package escola.semear.operacao.adaptador.entrada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(OutputCaptureExtension.class)
class RegistroDoPedidoFiltroErroTest {

    private static final String VALOR_MARCADO = "Aluno-Marcado-Exemplo";

    @Test
    @DisplayName("Erro que escapa registra 500 e o tipo do erro, sem a mensagem, e limpa o identificador")
    void erroQueEscapa(CapturedOutput saida) {
        MockHttpServletRequest pedido = new MockHttpServletRequest("POST", "/health");
        MockHttpServletResponse resposta = new MockHttpServletResponse();

        assertThatThrownBy(() -> new RegistroDoPedidoFiltro().doFilter(pedido, resposta, (p, r) -> {
            throw new IllegalStateException(VALOR_MARCADO);
        })).isInstanceOf(IllegalStateException.class);

        assertThat(saida.getOut())
                .contains("erro sem tratamento tipo=IllegalStateException")
                .contains("resposta=500")
                .doesNotContain(VALOR_MARCADO);
        assertThat(MDC.get(RegistroDoPedidoFiltro.CHAVE_DO_REGISTRO)).isNull();
    }
}
