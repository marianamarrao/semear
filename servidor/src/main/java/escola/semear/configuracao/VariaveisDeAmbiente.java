package escola.semear.configuracao;

import java.util.List;
import java.util.Map;

/** Confere, antes da partida, se as variáveis de ambiente obrigatórias existem. */
public final class VariaveisDeAmbiente {

    public static final List<String> OBRIGATORIAS = List.of("BANCO_URL", "BANCO_USUARIO", "BANCO_SENHA");

    private VariaveisDeAmbiente() {
    }

    /** Devolve os nomes que faltam ou estão vazios, na ordem de {@link #OBRIGATORIAS}. */
    public static List<String> faltando(Map<String, String> ambiente) {
        return OBRIGATORIAS.stream()
                .filter(nome -> ambiente.getOrDefault(nome, "").isBlank())
                .toList();
    }

    /** Para a partida com uma mensagem que diz quais variáveis faltam, sem mostrar nenhum valor. */
    public static void exigir(Map<String, String> ambiente) {
        List<String> faltam = faltando(ambiente);
        if (!faltam.isEmpty()) {
            throw new IllegalStateException(
                    "Falta a variável de ambiente " + String.join(", ", faltam) + ". Veja o arquivo .env.example.");
        }
    }
}
