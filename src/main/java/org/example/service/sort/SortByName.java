package org.example.service.sort;

import org.example.model.Student;

import java.util.Comparator;

// Стратегия сортировки: по имени (А–Я)
public class SortByName implements SortStrategy {

    @Override
    public String getName() {
        return "по имени (А–Я)";
    }

    @Override
    public Comparator<Student> comparator() {
        return Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    public String toString() {
        return getName();
    }
}
