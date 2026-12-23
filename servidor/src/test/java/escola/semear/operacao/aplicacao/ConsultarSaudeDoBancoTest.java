package escola.semear.operacao.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConsultarSaudeDoBancoTest {

    /** Relógio fixo que o teste adianta à mão. */
    static final class RelogioDeTeste extends Clock {
        private Instant agora = Instant.parse("2026-12-23T12:00:00Z");

        void adiantar(Duration d) {
            agora = agora.plus(d);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private final RelogioDeTeste relogio = new RelogioDeTeste();
    private final AtomicBoolean responde = new AtomicBoolean(true);
    private final AtomicInteger consultas = new AtomicInteger();
    private final ConsultarSaudeDoBanco caso = new ConsultarSaudeDoBanco(() -> {
        consultas.incrementAndGet();
        return responde.get();
    }, relogio, Duration.ofSeconds(10));

    @Test
    @DisplayName("AZ-05 banco que responde fica OK")
    void bancoQueResponde() {
        assertThat(caso.executar()).isEqualTo(ConsultarSaudeDoBanco.Estado.OK);
    }

    @Test
    @DisplayName("AZ-05 banco que não responde fica INDISPONIVEL")
    void bancoQueNaoResponde() {
        responde.set(false);

        assertThat(caso.executar()).isEqualTo(ConsultarSaudeDoBanco.Estado.INDISPONIVEL);
    }

    @Test
    @DisplayName("pedidos dentro de 10 segundos usam a última resposta e não consultam o banco")
    void guardaPorDezSegundos() {
        caso.executar();
        relogio.adiantar(Duration.ofSeconds(9));
        caso.executar();

        assertThat(consultas).hasValue(1);
    }

    @Test
    @DisplayName("passados 10 segundos, consulta o banco de novo")
    void consultaDeNovoDepoisDeDezSegundos() {
        caso.executar();
        responde.set(false);
        relogio.adiantar(Duration.ofSeconds(10));

        assertThat(caso.executar()).isEqualTo(ConsultarSaudeDoBanco.Estado.INDISPONIVEL);
        assertThat(consultas).hasValue(2);
    }
}
