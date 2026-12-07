package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Lesson;
import org.example.repository.LessonRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Реализация репозитория занятий для PostgreSQL
public class PgLessonRepository implements LessonRepository {

    private static final String SELECT =
            "SELECT l.id, l.group_id, g.name AS group_name, l.lesson_date, l.topic, l.room " +
            "FROM lessons l " +
            "JOIN study_groups g ON l.group_id = g.id ";

    @Override
    public List<Lesson> findAll() throws SQLException {
        List<Lesson> list = new ArrayList<>();
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY l.lesson_date, l.id");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                list.add(map(result));
            }
        }
        return list;
    }

    @Override
    public Optional<Lesson> findById(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE l.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    @Override
    public void add(Lesson l) throws SQLException {
        String sql = "INSERT INTO lessons (group_id, lesson_date, topic, room) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, l.getGroupId());
            statement.setDate(2, Date.valueOf(l.getDate()));
            statement.setString(3, l.getTopic());
            statement.setString(4, l.getRoom());
            statement.executeUpdate();
        }
    }

    @Override
    public void update(Lesson l) throws SQLException {
        String sql = "UPDATE lessons SET group_id = ?, lesson_date = ?, topic = ?, room = ? WHERE id = ?";
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, l.getGroupId());
            statement.setDate(2, Date.valueOf(l.getDate()));
            statement.setString(3, l.getTopic());
            statement.setString(4, l.getRoom());
            statement.setInt(5, l.getId());
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM lessons WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Lesson map(ResultSet r) throws SQLException {
        return new Lesson(
                r.getInt("id"),
                r.getInt("group_id"),
                r.getString("group_name"),
                r.getDate("lesson_date").toLocalDate(),
                r.getString("topic"),
                r.getString("room"));
    }
}
