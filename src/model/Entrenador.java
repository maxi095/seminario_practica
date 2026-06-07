package model;

/**
 * Clase que representa a un entrenador (coach) que administra el partido.
 * Demuestra el pilar de Herencia al extender de Persona.
 */
public class Entrenador extends Persona {
    private String nombreAcademia;

    public Entrenador(String nombre, String correo, String nombreAcademia) {
        super(nombre, correo);
        this.nombreAcademia = nombreAcademia;
    }

    @Override
    public String getIdentificacion() {
        return "Entrenador: " + getNombre() + " (Academia: " + nombreAcademia + ")";
    }

    // Getters y Setters - Encapsulamiento
    public String getNombreAcademia() {
        return nombreAcademia;
    }

    public void setNombreAcademia(String nombreAcademia) {
        this.nombreAcademia = nombreAcademia;
    }
}
