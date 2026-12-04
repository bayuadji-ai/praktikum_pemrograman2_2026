package p11;

import java.sql.*;

public class Db {
    private Db() { }

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/latihan_p11_243040040",
            "root", "");
    }
}