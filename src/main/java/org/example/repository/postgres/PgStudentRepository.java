package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Student;
import org.example.repository.StudentRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Реализация репозитория студентов для PostgreSQL (бывший класс DAO)
public class PgStudentRepository implements StudentRepository {

    private static final String SELECT =
            "SELECT s.id, s.name, s.age, s.phone, s.group_id, g.name AS group_name, g.language " +
            "FROM students s " +
            "LEFT JOIN study_groups g ON s.group_id = g.id ";

    // READ: все студенты
    @Override
    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY s.id");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                list.add(map(result));
            }
        }
        return list;
    }

    // READ: один студент по ID
    @Override
    public Optional<Student> findById(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE s.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    // CREATE
    @Override
    public void add(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, age, phone, group_id) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, s.getName());
            statement.setInt(2, s.getAge());
            statement.setString(3, s.getPhone());
            statement.setInt(4, s.getGroupId());
            statement.executeUpdate();
        }
    }

    // UPDATE
    @Override
    public void update(Student s) throws SQLException {
        String sql = "UPDATE students SET name = ?, age = ?, phone = ?, group_id = ? WHERE id = ?";
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, s.getName());
            statement.setInt(2, s.getAge());
            statement.setString(3, s.getPhone());
            statement.setInt(4, s.getGroupId());
            statement.setInt(5, s.getId());
            statement.executeUpdate();
        }
    }

    // DELETE
    @Override
    public void delete(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM students WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    // Строка результата запроса → объект Student
    private Student map(ResultSet r) throws SQLException {
        return new Student(
                r.getInt("id"),
                r.getString("name"),
                r.getInt("age"),
                r.getString("phone"),
                r.getInt("group_id"),
                r.getString("group_name"),
                r.getString("language"));
    }
}
