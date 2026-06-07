package exception;

/**
 * Excepción personalizada para errores en el flujo de puntaje (marcador inválido).
 */
public class MarcadorInvalidoException extends Exception {
    public MarcadorInvalidoException(String mensaje) {
        super(mensaje);
    }
}
