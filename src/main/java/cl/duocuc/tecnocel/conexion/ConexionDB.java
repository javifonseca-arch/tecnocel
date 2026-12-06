package cl.duocuc.tecnocel.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexionDB {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/tecnocel";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    private ConexionDB() {
    }

    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

}
