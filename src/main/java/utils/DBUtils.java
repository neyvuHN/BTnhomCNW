package utils;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Tien ich ket noi MySQL (XAMPP).
 * Tu dong doc cau hinh tu db.properties (neu co) de moi thanh vien tu chinh port/user/pass
 * ma khong gay conflict khi push Git.
 */
public class DBUtils {
    private static String host = "localhost";
    private static String port = "3306";
    private static String dbName = "hotel_db";
    private static String user = "root";
    private static String pass = "";

    static {
        try (InputStream is = DBUtils.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                host = props.getProperty("db.host", host).trim();
                port = props.getProperty("db.port", port).trim();
                dbName = props.getProperty("db.name", dbName).trim();
                user = props.getProperty("db.user", user).trim();
                pass = props.getProperty("db.pass", pass);
            }
        } catch (Exception e) {
            System.err.println("[DBUtils] Khong doc duoc db.properties, dung cau hinh mac dinh: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh";
        return DriverManager.getConnection(url, user, pass);
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (Exception ignored) {
            }
        }
    }
}
