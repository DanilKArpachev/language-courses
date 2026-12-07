package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Group;
import org.example.repository.GroupRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Реализация репозитория групп для PostgreSQL
public class PgGroupRepository implements GroupRepository {

    // Группа + имя преподавателя + количество студентов
    private static final String SELECT =
            "SELECT g.id, g.name, g.language, g.level, g.teacher_id, t.name AS teacher_name, " +
            "       COUNT(s.id) AS students_count " +
            "FROM study_groups g " +
            "JOIN teachers t      ON g.teacher_id = t.id " +
            "LEFT JOIN students s ON s.group_id = g.id ";

    private static final String GROUP_BY =
            "GROUP BY g.id, g.name, g.language, g.level, g.teacher_id, t.name ";

    @Override
    public List<Group> findAll() throws SQLException {
        List<Group> list = new ArrayList<>();
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + GROUP_BY + "ORDER BY g.id");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                list.add(map(result));
            }
        }
        return list;
    }

    @Override
    public Optional<Group> findById(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE g.id = ? " + GROUP_BY)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    @Override
    public void add(Group g) throws SQLException {
        String sql = "INSERT INTO study_groups (name, language, level, teacher_id) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, g.getName());
            statement.setString(2, g.getLanguage());
            statement.setString(3, g.getLevel());
            statement.setInt(4, g.getTeacherId());
            statement.executeUpdate();
        }
    }

    @Override
    public void update(Group g) throws SQLException {
        String sql = "UPDATE study_groups SET name = ?, language = ?, level = ?, teacher_id = ? WHERE id = ?";
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, g.getName());
            statement.setString(2, g.getLanguage());
            statement.setString(3, g.getLevel());
            statement.setInt(4, g.getTeacherId());
            statement.setInt(5, g.getId());
            statement.executeUpdate();
        }
    }

    // Группу со студентами база удалить не даст (FOREIGN KEY) — будет SQLException
    @Override
    public void delete(int id) throws SQLException {
        try (Connection connection = DBConnection.getInstance().connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM study_groups WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Group map(ResultSet r) throws SQLException {
        return new Group(
                r.getInt("id"),
                r.getString("name"),
                r.getString("language"),
                r.getString("level"),
                r.getInt("teacher_id"),
                r.getString("teacher_name"),
                r.getInt("students_count"));
    }
}
