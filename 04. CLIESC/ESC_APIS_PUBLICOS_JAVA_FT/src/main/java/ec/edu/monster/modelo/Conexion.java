package ec.edu.monster.modelo;

import ec.edu.monster.excepciones.ExcepcionMonster;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/api_paises"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "arquitecsw666";

    public Connection conectar() {
        try {
            // Garantiza el registro del driver aunque venga en el WAR y no en el classpath del servidor
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (ClassNotFoundException | SQLException e) {
            throw new ExcepcionMonster("No se pudo conectar con la base de datos", e);
        }
    }
}
