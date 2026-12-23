package escola.semear.exemplo.aplicacao.porta;

/** Porta única que decide se a pessoa alcança a turma. */
public interface Alcance {
    boolean alcanca(String pessoa, long turmaId);
}
