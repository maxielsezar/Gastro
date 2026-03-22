package org.example.losalerces.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {

    //private static final String URL = "jdbc:sqlite:C:/Users/Ada/Downloads/Los Alerces/data/los_alerces.db";
    private static final String URL = "jdbc:sqlite:D:/Los Alerces/data/los_alerces.db";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            throw new RuntimeException("Error conexión SQLite", e);
        }
    }
}
