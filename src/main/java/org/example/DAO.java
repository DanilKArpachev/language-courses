package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO — доступ к базе данных: все SQL-запросы по студентам и группам
public class DAO {

    // READ: все студенты
    public List<Student> getAll() throws SQLException {
        String sql = "SELECT s.id, s.name, s.age, s.phone, s.group_id, g.name AS group_name " +
                     "FROM students s " +
                     "LEFT JOIN study_groups g ON s.group_id = g.id " +
                     "ORDER BY s.id";

        List<Student> list = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                list.add(new Student(
                        result.getInt("id"),
                        result.getString("name"),
                        result.getInt("age"),
                        result.getString("phone"),
                        result.getInt("group_id"),
                        result.getString("group_name")
                ));
            }
        }
        return list;
    }

    //список групп
    public List<String> getGroups() throws SQLException {
        String sql = "SELECT id, name, language, level FROM study_groups ORDER BY id";

        List<String> groups = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                groups.add(result.getInt("id") + " - " + result.getString("name")
                        + " (" + result.getString("language") + ", " + result.getString("level") + ")");
            }
        }
        return groups;
    }

    // CREATE
    public void add(String name, int age, String phone, int groupId) throws SQLException {
        String sql = "INSERT INTO students (name, age, phone, group_id) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setInt(2, age);
            statement.setString(3, phone);
            statement.setInt(4, groupId);
            statement.executeUpdate();
        }
    }

    // UPDATE
    public void update(int id, String name, int age, String phone, int groupId) throws SQLException {
        String sql = "UPDATE students SET name = ?, age = ?, phone = ?, group_id = ? WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setInt(2, age);
            statement.setString(3, phone);
            statement.setInt(4, groupId);
            statement.setInt(5, id);
            statement.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
