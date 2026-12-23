package escola.semear.exemplo.adaptador.entrada;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import escola.semear.exemplo.aplicacao.ConsultarTurma;
import escola.semear.exemplo.aplicacao.TurmaConsultada;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Rotas só de teste. A pessoa vem num cabeçalho porque o login ainda não existe. */
@RestController
public class TurmaExemploController {

    /** Entrada com formato, tamanho e campos conhecidos. */
    public record NovaTurma(@NotBlank @Size(max = 60) String nome, @NotNull Integer ano) {
    }

    private final ConsultarTurma consultarTurma;

    public TurmaExemploController(ConsultarTurma consultarTurma) {
        this.consultarTurma = consultarTurma;
    }

    @GetMapping("/teste/exemplo/turmas/{id}")
    public Map<String, Object> turma(@RequestHeader("X-Pessoa-Exemplo") String pessoa, @PathVariable long id) {
        TurmaConsultada t = consultarTurma.executar(pessoa, id);
        return Map.of("id", t.id(), "nome", t.nome());
    }

    @PostMapping("/teste/exemplo/turmas")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> criar(@Valid @RequestBody NovaTurma nova) {
        return Map.of("nome", nova.nome(), "ano", nova.ano());
    }

    @GetMapping("/teste/exemplo/falha")
    public Map<String, Object> falha() {
        throw new IllegalStateException("Aluno-Marcado-Exemplo");
    }
}
