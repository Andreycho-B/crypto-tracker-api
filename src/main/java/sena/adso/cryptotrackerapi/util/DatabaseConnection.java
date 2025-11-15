package sena.adso.cryptotrackerapi.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    // Configuración de conexión
    private static final String URL = "jdbc:mysql://localhost:3306/crypto_tracker_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; 
    
    // Bloque estático para cargar el driver de MySQL
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL cargado correctamente");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error al cargar el driver de MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Obtiene una conexión a la base de datos
     * @return Connection
     * @throws SQLException 
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Conexión a BD exitosa");
            return conn;
        } catch (SQLException e) {
            System.err.println("❌ Error al conectar con la BD: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Cierra la conexión de manera segura
     * @param conn 
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("✅ Conexión cerrada correctamente");
            } catch (SQLException e) {
                System.err.println("❌ Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
    
    /**
     * Método para probar la conexión
     * @return boolean
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn != null && !conn.isClosed();
            if (isValid) {
                System.out.println("✅ Test de conexión: EXITOSO");
            }
            return isValid;
        } catch (SQLException e) {
            System.err.println("❌ Test de conexión: FALLIDO - " + e.getMessage());
            return false;
        }
    }
    
    // Método main para probar la conexión directamente
    public static void main(String[] args) {
        System.out.println("=== Probando conexión a MySQL ===");
        if (testConnection()) {
            System.out.println("🎉 ¡Conexión exitosa! La BD está lista.");
        } else {
            System.out.println("💥 No se pudo conectar. Verifica:");
            System.out.println("   1. MySQL está corriendo");
            System.out.println("   2. La BD 'crypto_tracker_db' existe");
            System.out.println("   3. Usuario y contraseña son correctos");
        }
    }
}