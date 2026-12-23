package escola.semear.exemplo.aplicacao;

/** Vale para turma que não existe e para turma que a pessoa não alcança: as duas respondem igual. */
public class TurmaNaoEncontrada extends RuntimeException {
    public TurmaNaoEncontrada() {
        super("turma não encontrada");
    }
}
