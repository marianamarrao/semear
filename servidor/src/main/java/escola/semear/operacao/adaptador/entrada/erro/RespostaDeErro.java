package escola.semear.operacao.adaptador.entrada.erro;

import java.util.List;

import org.slf4j.MDC;

import com.fasterxml.jackson.annotation.JsonInclude;

import escola.semear.operacao.adaptador.entrada.RegistroDoPedidoFiltro;

/**
 * O único formato de erro da API e o único lugar que o monta. O tratador dos controladores usa esta classe,
 * e os tratadores do Spring Security vão usar a mesma.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record RespostaDeErro(String codigo, String mensagem, String identificador, List<String> campos) {

    public static RespostaDeErro de(CodigoDeErro codigo) {
        return de(codigo, List.of());
    }

    public static RespostaDeErro de(CodigoDeErro codigo, List<String> campos) {
        String id = MDC.get(RegistroDoPedidoFiltro.CHAVE_DO_REGISTRO);
        return new RespostaDeErro(codigo.name(), codigo.mensagem(), id, List.copyOf(campos));
    }
}
