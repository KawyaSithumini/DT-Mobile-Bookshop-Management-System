package lk.ijse.dtmobilebookshop.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    final String DB_URL = "jdbc:mysql://localhost:3306/dt_mobile_bookshop_db";
    final String DB_USERNAME = "root";
    final String DB_PASSWORD = "Ijse@1234";
    
    private static DBConnection dbConnection;
    private Connection conn;
    
    private DBConnection() throws SQLException {
        conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }
    
    public static DBConnection getInstance() throws SQLException {
        if(dbConnection==null) {
            dbConnection = new DBConnection();
        }
        return dbConnection;
    }
    
    public Connection getConnection() throws SQLException {
        return conn;
    }
    
    public String getDatabaseUrl() {
    return DB_URL;
    }

    public String getUsername() {
        return DB_USERNAME;
    }

    public String getPassword() {
        return DB_PASSWORD;
    }
}