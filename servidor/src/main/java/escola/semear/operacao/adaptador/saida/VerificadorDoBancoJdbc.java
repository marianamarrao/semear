package escola.semear.operacao.adaptador.saida;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import escola.semear.operacao.aplicacao.porta.VerificadorDoBanco;

/** Cumpre a porta com um SELECT 1 limitado a poucos segundos. */
public class VerificadorDoBancoJdbc implements VerificadorDoBanco {

    private static final Logger LOG = LoggerFactory.getLogger(VerificadorDoBancoJdbc.class);
    private static final int LIMITE_SEGUNDOS = 3;

    private final JdbcTemplate jdbc;

    public VerificadorDoBancoJdbc(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.jdbc.setQueryTimeout(LIMITE_SEGUNDOS);
    }

    @Override
    public boolean responde() {
        try {
            Integer um = jdbc.queryForObject("SELECT 1", Integer.class);
            return Integer.valueOf(1).equals(um);
        } catch (RuntimeException e) {
            // Detalhe vai para o log, sem endereço nem senha; a resposta fica genérica.
            LOG.warn("Banco não respondeu: {}", e.getClass().getSimpleName());
            return false;
        }
    }
}
