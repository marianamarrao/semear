package escola.semear.operacao.adaptador.entrada.erro;

import org.springframework.http.HttpStatus;

/** Os códigos fixos da API, com o texto simples de cada um. */
public enum CodigoDeErro {
    ENTRADA_INVALIDA("O pedido não está no formato esperado. Confira os campos indicados."),
    SEM_SESSAO("Entre de novo para continuar."),
    SEM_PERMISSAO("Você não pode fazer isso."),
    NAO_ENCONTRADO("Não encontramos o que você pediu."),
    VERSAO_ANTIGA("Outra pessoa salvou antes. Confira o valor atual."),
    PERIODO_FECHADO("A turma está fechada neste trimestre."),
    GRANDE_DEMAIS("O envio passou do tamanho permitido."),
    REGRA_NAO_ATENDIDA("Ainda falta algo para concluir."),
    MUITAS_TENTATIVAS("Muitas tentativas. Espere um pouco e tente de novo."),
    ERRO_INTERNO("Algo deu errado do nosso lado. Tente de novo."),
    FORA_DO_AR("O sistema está fora do ar agora. Tente de novo em alguns minutos.");

    private final String mensagem;

    CodigoDeErro(String mensagem) {
        this.mensagem = mensagem;
    }

    public String mensagem() {
        return mensagem;
    }

    /** Para os erros que o próprio Spring recusa, escolhe o código pela resposta. */
    public static CodigoDeErro daResposta(HttpStatus status) {
        return switch (status) {
            case UNAUTHORIZED -> SEM_SESSAO;
            case FORBIDDEN -> SEM_PERMISSAO;
            case NOT_FOUND -> NAO_ENCONTRADO;
            case CONFLICT -> VERSAO_ANTIGA;
            case CONTENT_TOO_LARGE -> GRANDE_DEMAIS;
            case UNPROCESSABLE_CONTENT -> REGRA_NAO_ATENDIDA;
            case TOO_MANY_REQUESTS -> MUITAS_TENTATIVAS;
            case SERVICE_UNAVAILABLE -> FORA_DO_AR;
            default -> status.is4xxClientError() ? ENTRADA_INVALIDA : ERRO_INTERNO;
        };
    }
}
