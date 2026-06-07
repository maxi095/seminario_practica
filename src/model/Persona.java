package model;

/**
 * Clase base abstracta que representa a una persona en el sistema.
 * Demuestra el pilar de Abstracción en POO.
 */
public abstract class Persona {
    private String nombre;
    private String correo;

    public Persona(String nombre, String correo) {
        this.nombre = nombre;
        this.correo = correo;
    }

    /**
     * Método abstracto para obtener la identificación del rol de la persona.
     */
    public abstract String getIdentificacion();

    // Getters y Setters - Encapsulamiento
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
