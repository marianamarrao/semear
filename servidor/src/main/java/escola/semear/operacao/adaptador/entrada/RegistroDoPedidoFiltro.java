package escola.semear.operacao.adaptador.entrada;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Dá a cada pedido um identificador novo, devolve no cabeçalho e o coloca em todos os registros do pedido.
 * No fim, escreve uma linha só, com uma lista fechada de campos: identificador, método, modelo da rota,
 * resposta e tempo. Nunca registra corpo, parâmetros, endereço com números nem endereço de internet.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RegistroDoPedidoFiltro extends OncePerRequestFilter {

    public static final String CABECALHO = "X-Request-Id";
    public static final String CHAVE_DO_REGISTRO = "pedido";

    private static final Logger LOG = LoggerFactory.getLogger(RegistroDoPedidoFiltro.class);
    private static final Set<String> METODOS = Set.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
    private static final String SEM_ROTA = "sem-rota";

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        // O identificador que vier do navegador é ignorado: quem cria é sempre o servidor.
        String id = UUID.randomUUID().toString();
        resposta.setHeader(CABECALHO, id);
        MDC.put(CHAVE_DO_REGISTRO, id);
        long inicio = System.nanoTime();
        boolean escapou = false;
        try {
            cadeia.doFilter(pedido, resposta);
        } catch (ServletException | IOException | RuntimeException | Error e) {
            escapou = true;
            // Só o tipo, nunca a mensagem: ela pode repetir o que a pessoa digitou.
            LOG.error("erro sem tratamento tipo={}", e.getClass().getSimpleName());
            throw e;
        } finally {
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            // Erro que escapa vira 500 no servidor só depois deste filtro.
            int status = escapou ? HttpServletResponse.SC_INTERNAL_SERVER_ERROR : resposta.getStatus();
            LOG.info("metodo={} rota={} resposta={} ms={}", metodo(pedido), rota(pedido), status, ms);
            MDC.remove(CHAVE_DO_REGISTRO);
        }
    }

    private static String metodo(HttpServletRequest pedido) {
        String m = pedido.getMethod();
        return METODOS.contains(m) ? m : "OUTRO";
    }

    /** Só o modelo escrito no código, como /api/turmas/{id}; nunca o endereço que chegou. */
    private static String rota(HttpServletRequest pedido) {
        Object modelo = pedido.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return modelo instanceof String s ? s : SEM_ROTA;
    }
}
