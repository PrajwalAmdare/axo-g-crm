package com.axog.crm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ClearFollowUp {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://103.14.99.198:3306/axog_crm?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true", "root", "9QT2{gZvm[Gx~b");
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("UPDATE leads SET follow_up_date = NULL");
            System.out.println("Follow up dates cleared!");
            stmt.close();
            conn.close();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
