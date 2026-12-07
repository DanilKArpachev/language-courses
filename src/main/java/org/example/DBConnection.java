package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Подключение к базе данных.
 *
 * Паттерн SINGLETON: во всём приложении существует только один объект DBConnection.
 * Настройки (адрес, логин, пароль) читаются из файла db.properties один раз — при первом обращении.
 * Пароль больше не хранится в коде, поэтому код можно спокойно загружать в GitHub.
 */
public final class DBConnection {

    private static DBConnection instance;   // единственный экземпляр

    private final String url;
    private final String user;
    private final String password;

    // Конструктор private — создать объект через new снаружи нельзя
    private DBConnection() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "Не найден файл src/main/resources/db.properties.\n"
                        + "Скопируйте db.properties.example в db.properties и впишите свой пароль.");
            }
            props.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать db.properties: " + e.getMessage());
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
    }

    // Точка доступа к единственному экземпляру
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // Новое соединение с базой (закрывается через try-with-resources в DAO)
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    // Старый способ вызова — оставлен, чтобы уже написанный код продолжал работать
    public static Connection getConnection() throws SQLException {
        return getInstance().connect();
    }
}
