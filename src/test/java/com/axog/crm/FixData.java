package com.axog.crm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class FixData {
    public static void main(String[] args) {
        String url = "jdbc:mysql://103.14.99.198:3306/axog_crm?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "9QT2{gZvm[Gx~b";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            int rows = stmt.executeUpdate("ALTER TABLE leads MODIFY COLUMN follow_up_date VARCHAR(10)");
            System.out.println(">>> ALTERED TABLE: Changed follow_up_date to VARCHAR(10), result: " + rows);
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
