package org.example.service.sort;

import org.example.model.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Паттерн STRATEGY: способ сортировки студентов вынесен в отдельный объект.
 * Пользователь выбирает стратегию в выпадающем списке, а сервис просто применяет её —
 * без if/else на каждый вариант. Новый способ сортировки = новый класс,
 * старый код менять не нужно (принцип O из SOLID — Open/Closed).
 */
public interface SortStrategy {

    String getName();                       // название для выпадающего списка

    Comparator<Student> comparator();       // как сравнивать двух студентов

    // Отсортировать копию списка
    default List<Student> sort(List<Student> students) {
        List<Student> result = new ArrayList<>(students);
        result.sort(comparator());
        return result;
    }

    // Все доступные стратегии — для выпадающего списка
    static List<SortStrategy> all() {
        return List.of(new SortById(), new SortByName(), new SortByAge(), new SortByGroup());
    }
}
