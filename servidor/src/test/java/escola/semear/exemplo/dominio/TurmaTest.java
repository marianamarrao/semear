package escola.semear.exemplo.dominio;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Regra de domínio testada sem Spring e sem banco. */
class TurmaTest {

    @Test
    @DisplayName("Turma sem nome é recusada")
    void semNome() {
        assertThatThrownBy(() -> new Turma(1, " ")).isInstanceOf(IllegalArgumentException.class);
    }
}
