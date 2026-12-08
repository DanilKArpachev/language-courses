package org.example.service.sort;

import org.example.model.Student;

import java.util.Comparator;

// Стратегия сортировки: по ID
public class SortById implements SortStrategy {

    @Override
    public String getName() {
        return "по ID";
    }

    @Override
    public Comparator<Student> comparator() {
        return Comparator.comparingInt(Student::getId);
    }

    @Override
    public String toString() {
        return getName();
    }
}
