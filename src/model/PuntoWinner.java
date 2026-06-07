package model;

/**
 * Clase que representa un punto ganado de forma limpia (Winner).
 * Demuestra Herencia y Polimorfismo.
 */
public class PuntoWinner extends EventoPunto {
    private String tipoGolpe; // "SMASH", "VOLEA", "BANDEJA", "GLOBO", "SALIDA_PARED"

    public PuntoWinner(int cantidadToques, Jugador jugadorInvolucrado, String tipoGolpe) {
        super(cantidadToques, jugadorInvolucrado);
        this.tipoGolpe = tipoGolpe.toUpperCase();
    }

    @Override
    public String getDetalleEvento() {
        return "Punto Ganado (WINNER) por " + getJugadorInvolucrado().getNombre() + 
               " ejecutando " + tipoGolpe + " (" + getCantidadToques() + " toques en el rally)";
    }

    // Getters y Setters - Encapsulamiento
    public String getTipoGolpe() {
        return tipoGolpe;
    }

    public void setTipoGolpe(String tipoGolpe) {
        this.tipoGolpe = tipoGolpe.toUpperCase();
    }
}
