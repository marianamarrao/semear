package escola.semear.operacao.adaptador.entrada.erro;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import escola.semear.operacao.aplicacao.RecursoNaoEncontrado;
import tools.jackson.core.JacksonException;

/**
 * O único tratador de erros dos controladores. Nenhum controlador trata o próprio erro (há teste que confere).
 * A resposta nunca traz a mensagem da exceção nem o valor digitado.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(RecursoNaoEncontrado.class)
    public ResponseEntity<RespostaDeErro> naoEncontrado() {
        return responder(HttpStatus.NOT_FOUND, RespostaDeErro.de(CodigoDeErro.NAO_ENCONTRADO));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaDeErro> inesperado(Exception e) {
        // A causa vai para o registro, com o identificador do pedido; a mensagem fica de fora,
        // porque pode repetir o que a pessoa digitou.
        LOG.error("erro interno tipo={} origem={}", e.getClass().getSimpleName(), origem(e));
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, RespostaDeErro.de(CodigoDeErro.ERRO_INTERNO));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        List<String> campos = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField).distinct().sorted().toList();
        return corpo(HttpStatus.BAD_REQUEST, RespostaDeErro.de(CodigoDeErro.ENTRADA_INVALIDA, campos));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        return corpo(HttpStatus.BAD_REQUEST, RespostaDeErro.de(CodigoDeErro.ENTRADA_INVALIDA, campoDoJson(e)));
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException e, HttpHeaders headers,
            HttpStatusCode status, WebRequest pedido) {
        String campo = e instanceof MethodArgumentTypeMismatchException m ? m.getName() : e.getPropertyName();
        List<String> campos = campo == null ? List.of() : List.of(campo);
        return corpo(HttpStatus.BAD_REQUEST, RespostaDeErro.de(CodigoDeErro.ENTRADA_INVALIDA, campos));
    }

    /** Todos os outros erros que o Spring recusa sozinho passam por aqui e saem no mesmo formato. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest pedido) {
        HttpStatus s = HttpStatus.resolve(status.value());
        CodigoDeErro codigo = s == null ? CodigoDeErro.ERRO_INTERNO : CodigoDeErro.daResposta(s);
        return ResponseEntity.status(status).headers(headers).header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(RespostaDeErro.de(codigo));
    }

    private static List<String> campoDoJson(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof JacksonException je) {
            String caminho = je.getPath().stream()
                    .map(r -> r.getPropertyName() != null ? r.getPropertyName() : String.valueOf(r.getIndex()))
                    .reduce((a, b) -> a + "." + b).orElse(null);
            if (caminho != null) {
                return List.of(caminho);
            }
        }
        return List.of();
    }

    private static String origem(Throwable e) {
        StackTraceElement[] pilha = e.getStackTrace();
        return pilha.length == 0 ? "?" : pilha[0].getClassName() + "." + pilha[0].getMethodName() + ":" + pilha[0].getLineNumber();
    }

    private static ResponseEntity<RespostaDeErro> responder(HttpStatus status, RespostaDeErro corpo) {
        return ResponseEntity.status(status).header(HttpHeaders.CACHE_CONTROL, "no-store").body(corpo);
    }

    private static ResponseEntity<Object> corpo(HttpStatus status, RespostaDeErro corpo) {
        return ResponseEntity.status(status).header(HttpHeaders.CACHE_CONTROL, "no-store").body(corpo);
    }
}
