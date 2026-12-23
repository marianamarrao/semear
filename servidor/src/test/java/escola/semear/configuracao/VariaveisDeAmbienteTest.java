package escola.semear.configuracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VariaveisDeAmbienteTest {

    @Test
    @DisplayName("AZ-08 sem BANCO_URL, a mensagem diz qual variável falta")
    void dizQualFalta() {
        Map<String, String> ambiente = Map.of("BANCO_USUARIO", "u", "BANCO_SENHA", "s");

        assertThatThrownBy(() -> VariaveisDeAmbiente.exigir(ambiente))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Falta a variável de ambiente BANCO_URL. Veja o arquivo .env.example.");
    }

    @Test
    @DisplayName("AZ-08 variável vazia conta como ausente")
    void vaziaContaComoAusente() {
        Map<String, String> ambiente = Map.of("BANCO_URL", " ", "BANCO_USUARIO", "u", "BANCO_SENHA", "s");

        assertThat(VariaveisDeAmbiente.faltando(ambiente)).containsExactly("BANCO_URL");
    }

    @Test
    @DisplayName("AZ-08 a mensagem nunca mostra o valor de uma variável")
    void naoMostraValor() {
        Map<String, String> ambiente = Map.of("BANCO_URL", "valor-sentinela-url", "BANCO_USUARIO", "valor-sentinela-usuario");

        assertThatThrownBy(() -> VariaveisDeAmbiente.exigir(ambiente))
                .hasMessageContaining("BANCO_SENHA")
                .hasMessageNotContaining("valor-sentinela-url")
                .hasMessageNotContaining("valor-sentinela-usuario");
    }

    @Test
    @DisplayName("AZ-08 com todas as variáveis, a partida segue")
    void comTodasSegue() {
        Map<String, String> ambiente = Map.of("BANCO_URL", "x", "BANCO_USUARIO", "u", "BANCO_SENHA", "s");

        assertThatCode(() -> VariaveisDeAmbiente.exigir(ambiente)).doesNotThrowAnyException();
    }
}
