package escola.semear.exemplo.adaptador.saida;

import java.util.Map;
import java.util.Optional;

import escola.semear.exemplo.aplicacao.porta.Turmas;
import escola.semear.exemplo.dominio.Turma;

public class TurmasEmMemoria implements Turmas {

    private final Map<Long, Turma> turmas = Map.of(1L, new Turma(1, "Turma Exemplo A"), 2L, new Turma(2, "Turma Exemplo B"));

    @Override
    public Optional<Turma> buscar(long id) {
        return Optional.ofNullable(turmas.get(id));
    }
}
