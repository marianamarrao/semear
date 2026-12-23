package escola.semear.operacao.aplicacao;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import escola.semear.operacao.aplicacao.porta.VerificadorDoBanco;

/**
 * Caso de uso: informa só se o banco está funcionando, sem detalhe técnico (AZ-05).
 * Guarda a última resposta por alguns segundos, para pedidos repetidos não manterem o banco acordado.
 */
public class ConsultarSaudeDoBanco {

    public enum Estado { OK, INDISPONIVEL }

    public static final Duration VALIDADE_PADRAO = Duration.ofSeconds(10);

    private final VerificadorDoBanco verificador;
    private final Clock relogio;
    private final Duration validade;

    private Estado ultimo;
    private Instant verificadoEm;

    public ConsultarSaudeDoBanco(VerificadorDoBanco verificador, Clock relogio, Duration validade) {
        this.verificador = verificador;
        this.relogio = relogio;
        this.validade = validade;
    }

    public synchronized Estado executar() {
        Instant agora = relogio.instant();
        if (ultimo == null || !agora.isBefore(verificadoEm.plus(validade))) {
            ultimo = verificador.responde() ? Estado.OK : Estado.INDISPONIVEL;
            verificadoEm = agora;
        }
        return ultimo;
    }
}
