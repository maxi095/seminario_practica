package exception;

/**
 * Excepción personalizada para configuraciones incompletas o erróneas en el partido.
 */
public class ConfiguracionPartidoException extends Exception {
    public ConfiguracionPartidoException(String mensaje) {
        super(mensaje);
    }
}
