package escola.semear.operacao.aplicacao;

/**
 * Recusa comum a todos os módulos: o dado não existe ou a pessoa não o alcança. As duas respondem igual,
 * com 404, para não revelar o que existe.
 */
public class RecursoNaoEncontrado extends RuntimeException {

    public RecursoNaoEncontrado() {
        super("não encontrado");
    }
}
