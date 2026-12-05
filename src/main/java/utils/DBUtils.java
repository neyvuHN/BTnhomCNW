package utils;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtils {
    // Doi ten DB (template_db) theo de thi
    private static final String DB_NAME = "template_db";
    private static final String URL = "jdbc:mysql://localhost:3306/" + DB_NAME
            + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
