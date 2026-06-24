package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLManager {
    protected static Connection conn;
    public static Statement stat;

    public static synchronized void create(String host, int port, String database, String user, String pass) {
        try {
            Class.forName("com.mysql.jdbc.Driver");
        }
        catch (ClassNotFoundException e2) {
            System.out.println("Driver mysql not found!");
            System.exit(0);
        }
        String url = "jdbc:mysql://" + host +":"+port+"/" + database
                + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&useDynamicCharsetInfo=false";
        System.out.println("MySQL connect: " + url);
        try {
            SQLManager.conn = connect(url, user, pass);
            SQLManager.stat = SQLManager.conn.createStatement();
            System.out.println("Connect Success!");
        }
        catch (SQLException e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    private static Connection connect(String url, String user, String pass) throws SQLException {
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            if (pass != null && !pass.isEmpty() && isAccessDenied(e)) {
                System.out.println("MySQL password from config was rejected. Retrying with empty password for local MySQL...");
                return DriverManager.getConnection(url, user, "");
            }
            throw e;
        }
    }

    private static boolean isAccessDenied(SQLException e) {
        return e.getMessage() != null && e.getMessage().contains("Access denied");
    }

    public static synchronized boolean close() {
        System.out.println("Close connection to database");
        try {
            if (SQLManager.stat != null) {
                SQLManager.stat.close();
            }
            if (SQLManager.conn != null) {
                SQLManager.conn.close();
            }
            return true;
        }
        catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
