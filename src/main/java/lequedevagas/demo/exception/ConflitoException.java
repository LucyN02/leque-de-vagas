package lequedevagas.demo.exception;

// Conflito com o que já existe no banco: vira HTTP 409 no GlobalExceptionHandler.
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
