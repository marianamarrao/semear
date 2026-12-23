package escola.semear.operacao.adaptador.entrada;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Saúde do processo. Não toca no banco nem revela versão ou configuração (AZ-04). */
@RestController
public class SaudeController {

    @GetMapping("/health")
    public Map<String, String> saude() {
        return Map.of("estado", "ok");
    }
}
