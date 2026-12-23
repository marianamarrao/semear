package escola.semear.arquitetura.errada.adaptador.entrada;

import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Restrito ao controlador errado, para não mexer nos outros testes. */
@RestControllerAdvice(assignableTypes = ControladorQueTrataOProprioErro.class)
public class OutroTratadorGeral {
}
