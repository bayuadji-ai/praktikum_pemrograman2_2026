package latihan_p05_243040040.p05;

import java.sql.*;

public class Db {
    private Db() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/latihan_p11_243040040",
                "root",
                "");
    }

    public static Connection buka() throws SQLException {
        return getConnection();
    }
}