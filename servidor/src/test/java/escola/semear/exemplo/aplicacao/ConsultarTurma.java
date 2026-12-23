package escola.semear.exemplo.aplicacao;

import escola.semear.exemplo.aplicacao.porta.Alcance;
import escola.semear.exemplo.aplicacao.porta.Turmas;
import escola.semear.exemplo.dominio.Turma;

/** Caso de uso: confere o alcance antes de ler a turma. */
public class ConsultarTurma {

    private final Alcance alcance;
    private final Turmas turmas;

    public ConsultarTurma(Alcance alcance, Turmas turmas) {
        this.alcance = alcance;
        this.turmas = turmas;
    }

    public TurmaConsultada executar(String pessoa, long turmaId) {
        if (!alcance.alcanca(pessoa, turmaId)) {
            throw new TurmaNaoEncontrada();
        }
        Turma turma = turmas.buscar(turmaId).orElseThrow(TurmaNaoEncontrada::new);
        return new TurmaConsultada(turma.id(), turma.nome());
    }
}
