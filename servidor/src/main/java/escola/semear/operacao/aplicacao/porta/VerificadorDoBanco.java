package escola.semear.operacao.aplicacao.porta;

/** Porta: sabe perguntar ao banco se ele responde. */
public interface VerificadorDoBanco {

    /** Verdadeiro se uma consulta trivial respondeu; falso em qualquer falha. */
    boolean responde();
}
