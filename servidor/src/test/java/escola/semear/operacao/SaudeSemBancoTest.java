package escola.semear.operacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** O banco cai depois da partida: /health continua 200 e /health/banco vira 503 (AZ-04, AZ-05). */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SaudeSemBancoTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer BANCO = new PostgreSQLContainer("postgres:17.7-alpine");

    @LocalServerPort
    private int porta;

    private HttpResponse<String> pedir(String caminho) throws Exception {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho)).GET().build();
        return HttpClient.newHttpClient().send(pedido, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("AZ-04 e AZ-05 com o banco parado, /health dá 200 e /health/banco dá 503 genérico")
    void bancoParado() throws Exception {
        BANCO.getDockerClient().pauseContainerCmd(BANCO.getContainerId()).exec();
        try {
            HttpResponse<String> saude = pedir("/health");
            HttpResponse<String> banco = pedir("/health/banco");

            assertThat(saude.statusCode()).isEqualTo(200);
            assertThat(banco.statusCode()).isEqualTo(503);
            assertThat(banco.body()).isEqualTo("{\"banco\":\"indisponivel\"}");
        } finally {
            BANCO.getDockerClient().unpauseContainerCmd(BANCO.getContainerId()).exec();
        }
    }
}
