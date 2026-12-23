package escola.semear.exemplo.aplicacao.porta;

import java.util.Optional;

import escola.semear.exemplo.dominio.Turma;

public interface Turmas {
    Optional<Turma> buscar(long id);
}
