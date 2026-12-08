package org.example.service.sort;

import org.example.model.Student;

import java.util.Comparator;

// Стратегия сортировки: по группе
public class SortByGroup implements SortStrategy {

    @Override
    public String getName() {
        return "по группе";
    }

    @Override
    public Comparator<Student> comparator() {
        return Comparator.comparing((Student s) -> s.getGroupName() == null ? "" : s.getGroupName()).thenComparing(Student::getName);
    }

    @Override
    public String toString() {
        return getName();
    }
}
