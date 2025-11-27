package org.example.databasecreator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseCreator {
    public static void createDatabase() {
        try {

            Connection con = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/postgres", "postgres", "123");

            Statement stmt = con.createStatement();

            // Query to check if database exists
            String checkDb = "SELECT 1 FROM pg_database WHERE datname = 'empmgmtusingjpa'";

            ResultSet rs = stmt.executeQuery(checkDb);

            if (rs.next()) {
                System.out.println("Database already exists. Skipping creation.");
            }
            else {
                stmt.executeUpdate("CREATE DATABASE \"empmgmtusingjpa\"");
                System.out.println("Database 'empmgmtusingjpa' created successfully!");
            }

            rs.close();
            stmt.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Error → " + e.getMessage());
        }
    }
}
