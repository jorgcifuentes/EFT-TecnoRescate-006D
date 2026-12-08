package cl.duoc.prtecnorescate.database;

import java.sql.Connection;
import java.sql.SQLException;

/** Prueba rápida de conexión por consola. */
public class TestConnection {
    public static void main(String[] args) {
        try (Connection conexion = DatabaseConnection.abrir()) {
            System.out.println("Conexión exitosa a MySQL");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}