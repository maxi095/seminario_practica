package model;

/**
 * Clase que representa a un jugador de pádel.
 * Demuestra el pilar de Herencia al extender de Persona.
 */
public class Jugador extends Persona {
    private String posicionCancha; // "DRIVE" o "REVES"

    public Jugador(String nombre, String correo, String posicionCancha) {
        super(nombre, correo);
        this.posicionCancha = posicionCancha.toUpperCase();
    }

    @Override
    public String getIdentificacion() {
        return "Jugador: " + getNombre() + " (Posición: " + posicionCancha + ")";
    }

    // Getters y Setters - Encapsulamiento
    public String getPosicionCancha() {
        return posicionCancha;
    }

    public void setPosicionCancha(String posicionCancha) {
        if (posicionCancha != null && (posicionCancha.equalsIgnoreCase("DRIVE") || posicionCancha.equalsIgnoreCase("REVES"))) {
            this.posicionCancha = posicionCancha.toUpperCase();
        } else {
            throw new IllegalArgumentException("La posición debe ser DRIVE o REVES");
        }
    }
}
