package escola.semear.operacao.adaptador.entrada;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import escola.semear.operacao.aplicacao.ConsultarSaudeDoBanco;

/** Diz só se o banco funciona: sem versão, endereço ou mensagem de erro (AZ-05). */
@RestController
public class SaudeBancoController {

    private final ConsultarSaudeDoBanco consultar;

    public SaudeBancoController(ConsultarSaudeDoBanco consultar) {
        this.consultar = consultar;
    }

    @GetMapping("/health/banco")
    public ResponseEntity<Map<String, String>> saudeDoBanco() {
        return switch (consultar.executar()) {
            case OK -> ResponseEntity.ok(Map.of("banco", "ok"));
            case INDISPONIVEL -> ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("banco", "indisponivel"));
        };
    }
}
