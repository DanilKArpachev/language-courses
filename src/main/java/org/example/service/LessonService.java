package org.example.service;

import org.example.model.Lesson;
import org.example.repository.LessonRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Бизнес-логика по занятиям: CRUD, фильтр по группе, проверки, оповещение подписчиков
public class LessonService extends ObservableService {

    private final LessonRepository repository;

    public LessonService(LessonRepository repository) {
        this.repository = repository;
    }

    public List<Lesson> getAll() throws SQLException {
        return repository.findAll();
    }

    // Занятия одной группы (groupId = 0 — все занятия)
    public List<Lesson> getByGroup(int groupId) throws SQLException {
        List<Lesson> result = new ArrayList<>();
        for (Lesson lesson : repository.findAll()) {
            if (groupId == 0 || lesson.getGroupId() == groupId) {
                result.add(lesson);
            }
        }
        return result;
    }

    public void add(int groupId, LocalDate date, String topic, String room)
            throws ValidationException, SQLException {
        validate(groupId, date, topic, room);
        repository.add(new Lesson(0, groupId, null, date, topic.trim(), room.trim()));
        notifyListeners();
    }

    public void update(int id, int groupId, LocalDate date, String topic, String room)
            throws ValidationException, SQLException {
        validate(groupId, date, topic, room);
        repository.update(new Lesson(id, groupId, null, date, topic.trim(), room.trim()));
        notifyListeners();
    }

    public void delete(int id) throws SQLException {
        repository.delete(id);
        notifyListeners();
    }

    private void validate(int groupId, LocalDate date, String topic, String room) throws ValidationException {
        if (groupId <= 0) {
            throw new ValidationException("Выберите группу.");
        }
        if (date == null) {
            throw new ValidationException("Введите дату в формате ГГГГ-ММ-ДД.");
        }
        if (topic == null || topic.isBlank()) {
            throw new ValidationException("Введите тему занятия.");
        }
        if (room == null || room.isBlank()) {
            throw new ValidationException("Введите кабинет.");
        }
    }
}
