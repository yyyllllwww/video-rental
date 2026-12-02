package com.video.rental.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 公共数据库工具类：统一读取 db.properties、加载驱动、获取连接、关闭资源。
 * 实验三分层重构抽取的公共组件，DAO 不再各自重复写连接与关闭逻辑。
 * 实验五加固：数据库地址/端口/账号/密码全部外置到配置文件，代码中无硬编码。
 */
public final class DBUtil {
    private static final Properties PROPS = new Properties();
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("找不到 db.properties，请检查 src/main/resources 目录");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("jdbc.driver"));
            url = PROPS.getProperty("jdbc.url");
            username = PROPS.getProperty("jdbc.username");
            password = PROPS.getProperty("jdbc.password");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** 统一关闭资源，避免每个 DAO 重复 try-catch。 */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception ignored) {
                    // 关闭失败不影响主流程
                }
            }
        }
    }

    public static String getJdbcUrl() {
        return url;
    }
}
