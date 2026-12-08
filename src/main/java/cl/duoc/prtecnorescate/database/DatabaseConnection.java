package cl.duoc.prtecnorescate.database;

import cl.duoc.prtecnorescate.exception.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Parámetros de conexión centralizados y apertura de la conexión (EA3). */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/tecnorescate_db"
            + "?allowPublicKeyRetrieval=true&connectTimeout=5000&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private DatabaseConnection() {
    }

    /** Abre una conexión nueva. Quien la recibe debe cerrarla (try-with-resources). */
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Convierte un SQLException en un mensaje comprensible para el usuario. */
    public static PersistenciaException traducir(String operacion, SQLException e) {
        String estadoSql = e.getSQLState();
        if (estadoSql != null && estadoSql.startsWith("08")) {
            return new PersistenciaException("No se pudo " + operacion + ": no hay conexión con la base de "
                    + "datos. Verifique que MySQL esté iniciado.", e);
        }
        return new PersistenciaException("No se pudo " + operacion + ": " + e.getMessage(), e);
    }

}