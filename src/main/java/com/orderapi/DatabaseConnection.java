package com.orderapi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Database connection class
public class DatabaseConnection {
    
    //Database details
    private static final String URL = "jdbc:mysql://localhost:3306/order_management";
    private static final String USER = "root";
    private static final String PASSWORD = "root";
    
    //Get connection
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}