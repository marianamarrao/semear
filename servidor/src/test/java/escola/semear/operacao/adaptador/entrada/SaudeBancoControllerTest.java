package escola.semear.operacao.adaptador.entrada;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import escola.semear.operacao.aplicacao.ConsultarSaudeDoBanco;

@WebMvcTest(SaudeBancoController.class)
@Import(SaudeBancoControllerTest.Banco.class)
class SaudeBancoControllerTest {

    @TestConfiguration
    static class Banco {
        static final AtomicBoolean RESPONDE = new AtomicBoolean(true);

        @Bean
        ConsultarSaudeDoBanco consultarSaudeDoBanco() {
            return new ConsultarSaudeDoBanco(RESPONDE::get, Clock.systemUTC(), Duration.ZERO);
        }
    }

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void bancoLigado() {
        Banco.RESPONDE.set(true);
    }

    @Test
    @DisplayName("AZ-05 banco ligado: /health/banco responde 200")
    void ligado() throws Exception {
        mvc.perform(get("/health/banco"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"banco\":\"ok\"}", true));
    }

    @Test
    @DisplayName("AZ-05 banco desligado: /health/banco responde 503 com corpo genérico")
    void desligado() throws Exception {
        Banco.RESPONDE.set(false);

        mvc.perform(get("/health/banco"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().json("{\"banco\":\"indisponivel\"}", true));
    }
}
