package qlsv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    // SUA CAC THONG SO NAY THEO SQL SERVER TREN MAY CUA BAN.
    // Vi du SQL Server Express: localhost\\SQLEXPRESS
    private static final String URL =
        "jdbc:sqlserver://localhost:1433;databaseName=QuanLySinhVien;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "123456";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
