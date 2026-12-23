package escola.semear.exemplo.adaptador.entrada;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import escola.semear.exemplo.aplicacao.ConsultarTurma;
import escola.semear.exemplo.aplicacao.TurmaNaoEncontrada;
import escola.semear.exemplo.aplicacao.TurmaConsultada;

/** Rota só de teste. A pessoa vem num cabeçalho porque o login ainda não existe. */
@RestController
public class TurmaExemploController {

    private final ConsultarTurma consultarTurma;

    public TurmaExemploController(ConsultarTurma consultarTurma) {
        this.consultarTurma = consultarTurma;
    }

    @GetMapping("/teste/exemplo/turmas/{id}")
    public Map<String, Object> turma(@RequestHeader("X-Pessoa-Exemplo") String pessoa, @PathVariable long id) {
        TurmaConsultada t = consultarTurma.executar(pessoa, id);
        return Map.of("id", t.id(), "nome", t.nome());
    }

    @ExceptionHandler(TurmaNaoEncontrada.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> naoEncontrada() {
        return Map.of("codigo", "NAO_ENCONTRADO");
    }
}
