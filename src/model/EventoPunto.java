package model;

import java.time.LocalDateTime;

/**
 * Clase abstracta que representa un evento de punto registrado durante el partido.
 * Demuestra los pilares de Abstracción y Encapsulamiento.
 */
public abstract class EventoPunto {
    private LocalDateTime marcaTiempo;
    private int cantidadToques;
    private Jugador jugadorInvolucrado;

    public EventoPunto(int cantidadToques, Jugador jugadorInvolucrado) {
        this.marcaTiempo = LocalDateTime.now();
        this.cantidadToques = cantidadToques;
        this.jugadorInvolucrado = jugadorInvolucrado;
    }

    /**
     * Método polimórfico para obtener el detalle textual del evento.
     */
    public abstract String getDetalleEvento();

    // Getters y Setters - Encapsulamiento
    public LocalDateTime getMarcaTiempo() {
        return marcaTiempo;
    }

    public int getCantidadToques() {
        return cantidadToques;
    }

    public void setCantidadToques(int cantidadToques) {
        if (cantidadToques >= 0) {
            this.cantidadToques = cantidadToques;
        } else {
            throw new IllegalArgumentException("La cantidad de toques no puede ser negativa.");
        }
    }

    public Jugador getJugadorInvolucrado() {
        return jugadorInvolucrado;
    }

    public void setJugadorInvolucrado(Jugador jugadorInvolucrado) {
        this.jugadorInvolucrado = jugadorInvolucrado;
    }
}
