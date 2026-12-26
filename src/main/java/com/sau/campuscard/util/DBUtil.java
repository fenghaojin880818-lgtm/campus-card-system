package com.sau.campuscard.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/** JDBC 连接工具：从 classpath 下 db.properties 读取配置。 */
public final class DBUtil {
    private static final Properties PROPS = new Properties();
    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) throw new IllegalStateException("未找到 db.properties");
            PROPS.load(in);
            Class.forName(PROPS.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private DBUtil() {}
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                PROPS.getProperty("jdbc.url"),
                PROPS.getProperty("jdbc.username"),
                PROPS.getProperty("jdbc.password"));
    }
}
