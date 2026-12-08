package org.example.service.sort;

import org.example.model.Student;

import java.util.Comparator;

// Стратегия сортировки: по возрасту
public class SortByAge implements SortStrategy {

    @Override
    public String getName() {
        return "по возрасту";
    }

    @Override
    public Comparator<Student> comparator() {
        return Comparator.comparingInt(Student::getAge).thenComparing(Student::getName);
    }

    @Override
    public String toString() {
        return getName();
    }
}
