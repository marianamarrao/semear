package escola.semear.exemplo.adaptador.saida;

import java.util.Map;
import java.util.Set;

import escola.semear.exemplo.aplicacao.porta.Alcance;

/** A professora fictícia alcança a turma 1 e a 99, que não existe. */
public class AlcanceEmMemoria implements Alcance {

    private final Map<String, Set<Long>> atribuicoes = Map.of("professora-exemplo", Set.of(1L, 99L));

    @Override
    public boolean alcanca(String pessoa, long turmaId) {
        return atribuicoes.getOrDefault(pessoa, Set.of()).contains(turmaId);
    }
}
