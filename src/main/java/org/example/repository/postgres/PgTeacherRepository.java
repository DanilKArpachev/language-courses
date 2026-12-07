package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Teacher;
import org.example.repository.TeacherRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Реализация репозитория преподавателей для PostgreSQL (только чтение)
public class PgTeacherRepository implements TeacherRepository {

    private static final String SELECT = "SELECT id, name, language, phone FROM teachers ";

    @Override
    public List<Teacher> findAll() throws SQLException {
        List<Teacher> list = new ArrayList<>();
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY name");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                list.add(map(result));
            }
        }
        return list;
    }

    @Override
    public Optional<Teacher> findById(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    private Teacher map(ResultSet r) throws SQLException {
        return new Teacher(r.getInt("id"), r.getString("name"), r.getString("language"), r.getString("phone"));
    }
}
