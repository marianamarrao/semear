package escola.semear.arquitetura.errada.adaptador.entrada;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ControladorQueTrataOProprioErro {

    @ExceptionHandler(IllegalStateException.class)
    public String trataSozinho() {
        return "erro do meu jeito";
    }
}
