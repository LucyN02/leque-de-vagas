package lequedevagas.demo.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Todos os erros saem no formato Problem Details (RFC 9457).
 * Estende ResponseEntityExceptionHandler para que os erros do próprio Spring
 * (JSON malformado, 415, 405, tipo de parâmetro errado, rota inexistente...)
 * também saiam como Problem Details, e nunca como 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler(CampoInvalidoException.class)
    public ProblemDetail tratarCampoInvalido(CampoInvalidoException ex) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                ex.getCampo() + ": " + ex.getMessage());
        problema.setProperty("erros", List.of(ex.getCampo() + ": " + ex.getMessage()));
        return problema;
    }

    @ExceptionHandler({RecursoJaExisteException.class, EmailJaCadastradoException.class})
    public ProblemDetail tratarJaExiste(RuntimeException ex) {
        return problema(HttpStatus.CONFLICT, "Recurso já existe", ex.getMessage());
    }

    @ExceptionHandler(RecursoEmUsoException.class)
    public ProblemDetail tratarEmUso(RecursoEmUsoException ex) {
        return problema(HttpStatus.CONFLICT, "Recurso em uso", ex.getMessage());
    }

    // Rede de segurança: se duas requisições passarem juntas pela checagem do service,
    // a constraint do banco (unique / foreign key) segura, e a resposta é 409, não 500.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail tratarIntegridade(DataIntegrityViolationException ex) {
        return problema(HttpStatus.CONFLICT, "Conflito com dados existentes",
                "A operação viola uma regra de integridade do banco (registro duplicado ou ainda referenciado).");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail tratarPropriedadeInexistente(PropertyReferenceException ex) {
        return problema(HttpStatus.BAD_REQUEST, "Parâmetro inválido",
                "O campo '" + ex.getPropertyName() + "' não existe.");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail tratarConstraintViolation(ConstraintViolationException ex) {
        List<String> erros = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .toList();
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Erro de validação",
                "Um ou mais parâmetros são inválidos.");
        problema.setProperty("erros", erros);
        return problema;
    }

    // Corpo da requisição (@Valid @RequestBody) com campos inválidos.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<String> erros = new ArrayList<>();
        for (FieldError campo : ex.getBindingResult().getFieldErrors()) {
            erros.add(campo.getField() + ": " + campo.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(erro -> erros.add(erro.getDefaultMessage()));

        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Erro de validação",
                "Um ou mais campos são inválidos.");
        problema.setProperty("erros", erros);
        return handleExceptionInternal(ex, problema, headers, HttpStatus.BAD_REQUEST, request);
    }

    // Parâmetros de rota / query string (@RequestParam com @Size etc.) inválidos.
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<String> erros = ex.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Erro de validação",
                "Um ou mais parâmetros são inválidos.");
        problema.setProperty("erros", erros);
        return handleExceptionInternal(ex, problema, headers, HttpStatus.BAD_REQUEST, request);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
