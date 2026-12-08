package org.example.service;

import org.example.model.Group;
import org.example.model.Lesson;
import org.example.repository.GroupRepository;
import org.example.repository.LessonRepository;
import org.example.repository.StudentRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Статистика по курсам: считается из данных базы (вызывается из фонового потока)
public class StatsService {

    // Результат подсчёта
    public record Stats(int students, int groups, int lessons, int upcomingLessons,
                        Map<String, Integer> studentsByLanguage, LocalTime updatedAt) {}

    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final LessonRepository lessonRepository;

    public StatsService(StudentRepository studentRepository, GroupRepository groupRepository,
                        LessonRepository lessonRepository) {
        this.studentRepository = studentRepository;
        this.groupRepository = groupRepository;
        this.lessonRepository = lessonRepository;
    }

    public Stats collect() throws SQLException {
        List<Group> groups = groupRepository.findAll();
        List<Lesson> lessons = lessonRepository.findAll();
        int students = studentRepository.findAll().size();

        // Map «язык → число студентов». TreeMap — ключи по алфавиту
        Map<String, Integer> byLanguage = new TreeMap<>();
        for (Group g : groups) {
            byLanguage.merge(g.getLanguage(), g.getStudentsCount(), Integer::sum);
        }

        // Сколько занятий ещё впереди (сегодня и позже)
        LocalDate today = LocalDate.now();
        int upcoming = 0;
        for (Lesson l : lessons) {
            if (!l.getDate().isBefore(today)) upcoming++;
        }

        return new Stats(students, groups.size(), lessons.size(), upcoming, byLanguage, LocalTime.now());
    }
}
