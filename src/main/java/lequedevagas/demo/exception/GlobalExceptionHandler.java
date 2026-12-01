package lequedevagas.demo.exception;

import lequedevagas.demo.dto.ErroRespostaDTO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroRespostaDTO> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        ErroRespostaDTO erro = new ErroRespostaDTO(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Recurso não encontrado",
                List.of(ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroRespostaDTO> tratarValidacao(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .toList();

        ErroRespostaDTO erro = new ErroRespostaDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Erro de validação",
                erros
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(CampoInvalidoException.class)
    public ResponseEntity<ErroRespostaDTO> tratarCampoInvalido(CampoInvalidoException ex) {
        ErroRespostaDTO erro = new ErroRespostaDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Dados inválidos",
                List.of(ex.getCampo() + ": " + ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    // ---- 409: conflitos ----
    // Inclui as exceções da frente 2 (empresa), que antes não tinham handler e davam 500.

    @ExceptionHandler({
            ConflitoException.class,
            EmailJaCadastradoException.class,
            RecursoJaExisteException.class,
            RecursoEmUsoException.class
    })
    public ResponseEntity<ErroRespostaDTO> tratarConflito(RuntimeException ex) {
        return conflito(ex.getMessage());
    }

    // Rede de segurança: se o banco recusar um dado (chave estrangeira, valor único),
    // a resposta é 409 e não 500. Ex.: apagar uma vaga que tem candidaturas.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroRespostaDTO> tratarIntegridade(DataIntegrityViolationException ex) {
        return conflito("A operação conflita com dados que já estão gravados.");
    }

    private ResponseEntity<ErroRespostaDTO> conflito(String mensagem) {
        ErroRespostaDTO erro = new ErroRespostaDTO(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Conflito",
                List.of(mensagem)
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }
}
