package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBManager {

    private static String dbURL;
    private static String dbUser;
    private static String dbPassword;

    private DBManager() {
    }

    public static void configure(String protocol, String driver, String host, String port,
            String name, String user, String password) {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL driver jar (mysql-connector-j) not found in WEB-INF/lib", e);
        }

        String url = protocol + host + ":" + port + "/" + name;
        if (host.contains("tidbcloud.com")) {
            url += "?sslMode=VERIFY_IDENTITY";
        }
        dbURL = url;
        dbUser = user;
        dbPassword = password;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbURL, dbUser, dbPassword);
    }
}
