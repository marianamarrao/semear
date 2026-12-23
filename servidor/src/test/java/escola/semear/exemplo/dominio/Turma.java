package escola.semear.exemplo.dominio;

/** Regra de domínio em Java puro: uma turma sempre tem nome. */
public record Turma(long id, String nome) {

    public Turma {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("turma sem nome");
        }
    }
}
