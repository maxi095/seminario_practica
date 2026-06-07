package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Gestor de persistencia JDBC para MySQL.
 * Provee una conexión local a MySQL y maneja excepciones
 * permitiendo una degradación elegante a simulación en memoria.
 */
public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/padel_analytics?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Contraseña en blanco por defecto en instalaciones locales
    
    private Connection connection;
    private boolean conectado;

    public DatabaseManager() {
        this.conectado = false;
        try {
            // Intentar cargar el driver de MySQL mediante reflexión
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            this.conectado = true;
            System.out.println("[MySQL] Conectado exitosamente a la base de datos local 'padel_analytics'.");
        } catch (ClassNotFoundException e) {
            System.out.println("[MySQL - AVISO] Driver JDBC de MySQL no encontrado en el classpath.");
            System.out.println("[SISTEMA] Iniciando en modo híbrido con simulación en memoria.");
        } catch (SQLException e) {
            System.out.println("[MySQL - AVISO] No se pudo establecer conexión con MySQL (localhost:3306).");
            System.out.println("[SISTEMA] Iniciando en modo híbrido con simulación en memoria.");
        }
    }

    /**
     * Inserta un evento de punto en la base de datos de forma asíncrona/degradable.
     */
    public void insertarPunto(int idSet, int idJugador, String tipoEvento, String tipoGolpe, int cantidadToques, boolean ganadorLocal) {
        if (!conectado) return; // Fallback silencioso en memoria
        
        String sql = "INSERT INTO evento_punto (id_set, id_jugador, tipo_evento, tipo_golpe, cantidad_toques, ganador_local) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idSet);
            pstmt.setInt(2, idJugador);
            pstmt.setString(3, tipoEvento);
            pstmt.setString(4, tipoGolpe);
            pstmt.setInt(5, cantidadToques);
            pstmt.setBoolean(6, ganadorLocal);
            pstmt.executeUpdate();
            System.out.println("[MySQL] Punto guardado físicamente en la tabla 'evento_punto'.");
        } catch (SQLException e) {
            System.err.println("[MySQL - ERROR] No se pudo guardar el registro: " + e.getMessage());
        }
    }

    /**
     * Elimina el último punto de un set en la base de datos (Undo).
     */
    public void eliminarUltimoPunto(int idSet) {
        if (!conectado) return;
        
        // Query para eliminar el último evento de punto del set
        String sql = "DELETE FROM evento_punto WHERE id_set = ? ORDER BY id_evento DESC LIMIT 1";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idSet);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[MySQL] Último punto eliminado físicamente en la tabla 'evento_punto'.");
            }
        } catch (SQLException e) {
            System.err.println("[MySQL - ERROR] No se pudo deshacer en BD: " + e.getMessage());
        }
    }

    public boolean isConectado() {
        return conectado;
    }

    public void cerrar() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[MySQL] Conexión cerrada.");
            } catch (SQLException e) {
                // Ignorar
            }
        }
    }
}
