package lequedevagas.demo.exception;

public class RecursoJaExisteException extends RuntimeException {
    public RecursoJaExisteException(String oque, String identificador) {
        super(oque + " " + identificador + " já existe.");
    }
}
