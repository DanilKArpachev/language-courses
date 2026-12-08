package org.example.service;

import org.example.model.Group;
import org.example.model.Teacher;
import org.example.repository.GroupRepository;
import org.example.repository.TeacherRepository;

import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// Бизнес-логика по группам: CRUD, проверки, оповещение подписчиков (Observer)
public class GroupService extends ObservableService {

    // Допустимые уровни языка. Set — потому что значения уникальны и нужна быстрая проверка contains()
    public static final Set<String> LEVELS =
            new LinkedHashSet<>(List.of("A1", "A2", "B1", "B2", "C1", "C2"));

    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;

    public GroupService(GroupRepository groupRepository, TeacherRepository teacherRepository) {
        this.groupRepository = groupRepository;
        this.teacherRepository = teacherRepository;
    }

    public List<Group> getAll() throws SQLException {
        return groupRepository.findAll();
    }

    public List<Teacher> getTeachers() throws SQLException {
        return teacherRepository.findAll();
    }

    public void add(String name, String language, String level, int teacherId)
            throws ValidationException, SQLException {
        validate(name, language, level, teacherId);
        groupRepository.add(new Group(0, name.trim(), language.trim(), level, teacherId, null, 0));
        notifyListeners();
    }

    public void update(int id, String name, String language, String level, int teacherId)
            throws ValidationException, SQLException {
        validate(name, language, level, teacherId);
        groupRepository.update(new Group(id, name.trim(), language.trim(), level, teacherId, null, 0));
        notifyListeners();
    }

    public void delete(int id) throws ValidationException, SQLException {
        try {
            groupRepository.delete(id);
        } catch (SQLException e) {
            // 23503 — нарушение внешнего ключа: в группе ещё есть студенты
            if ("23503".equals(e.getSQLState())) {
                throw new ValidationException("В группе есть студенты. "
                        + "Сначала переведите их в другую группу или удалите.");
            }
            throw e;
        }
        notifyListeners();
    }

    private void validate(String name, String language, String level, int teacherId) throws ValidationException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Введите название группы (например, ENG-B2).");
        }
        if (language == null || language.isBlank()) {
            throw new ValidationException("Введите язык.");
        }
        if (!LEVELS.contains(level)) {
            throw new ValidationException("Уровень должен быть одним из: " + LEVELS);
        }
        if (teacherId <= 0) {
            throw new ValidationException("Выберите преподавателя.");
        }
    }
}
