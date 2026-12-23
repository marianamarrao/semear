package escola.semear.operacao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Sobe a aplicação inteira com PostgreSQL de verdade em contêiner (AZ-07). */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SaudeComBancoRealTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer BANCO = new PostgreSQLContainer("postgres:17.7-alpine");

    @LocalServerPort
    private int porta;

    @Autowired
    private JdbcTemplate jdbc;

    private HttpResponse<String> pedir(String caminho) throws Exception {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho)).GET().build();
        return HttpClient.newHttpClient().send(pedido, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("AZ-07 /health responde 200 com a aplicação inteira")
    void saude() throws Exception {
        HttpResponse<String> resposta = pedir("/health");

        assertThat(resposta.statusCode()).isEqualTo(200);
        assertThat(resposta.body()).isEqualTo("{\"estado\":\"ok\"}");
    }

    @Test
    @DisplayName("AZ-05 /health/banco responde 200 com o PostgreSQL de verdade")
    void saudeDoBanco() throws Exception {
        HttpResponse<String> resposta = pedir("/health/banco");

        assertThat(resposta.statusCode()).isEqualTo(200);
        assertThat(resposta.body()).isEqualTo("{\"banco\":\"ok\"}");
    }

    @Test
    @DisplayName("AZ-03 a migration inicial foi aplicada uma vez, com sucesso")
    void migrationAplicada() {
        assertThat(jdbc.queryForList("SELECT version FROM flyway_schema_history WHERE success", String.class))
                .containsExactly("1");
    }
}
