package tn.unishop.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBUtil {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) throw new IllegalStateException("Fichier db.properties introuvable dans le classpath.");
            PROPERTIES.load(input);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() { }

    public static Connection getConnection() throws SQLException {
        String url = required("db.url");
        String user = required("db.user");
        String password = configured("db.password", "UNISHOP_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    private static String configured(String key, String env, String fallback) {
        String value = System.getenv(env);
        return value != null ? value : PROPERTIES.getProperty(key, fallback);
    }

    private static String required(String key) {
        String value = configured(key, key.equals("db.url") ? "UNISHOP_DB_URL" : "UNISHOP_DB_USER", null);
        if (value == null || value.isBlank()) throw new IllegalStateException("Propriété manquante : " + key);
        return value.trim();
    }
}
