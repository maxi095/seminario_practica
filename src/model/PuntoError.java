package model;

/**
 * Clase que representa un punto ganado por error del rival.
 * Demuestra Herencia y Polimorfismo.
 */
public class PuntoError extends EventoPunto {
    private String tipoError; // "FORZADO" o "NO_FORZADO"

    public PuntoError(int cantidadToques, Jugador jugadorInvolucrado, String tipoError) {
        super(cantidadToques, jugadorInvolucrado);
        this.tipoError = tipoError.toUpperCase();
    }

    @Override
    public String getDetalleEvento() {
        return "Punto Rival por Error (" + tipoError + ") de " + getJugadorInvolucrado().getNombre() + 
               " (" + getCantidadToques() + " toques en el rally)";
    }

    // Getters y Setters - Encapsulamiento
    public String getTipoError() {
        return tipoError;
    }

    public void setTipoError(String tipoError) {
        this.tipoError = tipoError.toUpperCase();
    }
}
