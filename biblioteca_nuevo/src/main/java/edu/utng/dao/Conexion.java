package edu.utng.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexion {

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
          + "databaseName=biblioteca;"
          + "user=sa;"
          + "password=Proyecto123!;"
          + "encrypt=true;"
          + "trustServerCertificate=true;";

    public static Connection getConexion() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de SQL Server en el classpath.", e);
        }
        return DriverManager.getConnection(URL);
    }

    public static void inicializarBaseDatos() {
        String sql = "IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'libros') "
                   + "CREATE TABLE libros ("
                   + "  id INT IDENTITY(1,1) PRIMARY KEY,"
                   + "  titulo NVARCHAR(255) NOT NULL,"
                   + "  autor NVARCHAR(255) NOT NULL,"
                   + "  anio INT NOT NULL"
                   + ");";

        String sqlUsuarios = "IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'usuarios') "
                   + "CREATE TABLE usuarios ("
                   + "  id INT IDENTITY(1,1) PRIMARY KEY,"
                   + "  nombre NVARCHAR(255) NOT NULL,"
                   + "  correo NVARCHAR(150) UNIQUE,"
                   + "  telefono NVARCHAR(50)"
                   + ");";

        try (Connection conn = getConexion();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            System.out.println("Base de datos y tabla 'libros' verificadas/creadas con éxito.");

            stmt.execute(sqlUsuarios);
            System.out.println("Tabla 'usuarios' verificada/creada con éxito.");

        } catch (SQLException e) {
            System.err.println("Error al inicializar la base de datos: " + e.getMessage());
        }
    }
}
