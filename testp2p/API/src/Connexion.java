package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connexion {

    private static final String URL = "jdbc:mysql://localhost/try";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection dbconnect() throws SQLException{
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connexion réussie à Mysql !");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC introuvable !");
        } catch (SQLException e) {
            System.err.println("Erreur SQL : " + e.getMessage());
        }
        return conn;
    }
}
