package org.example.repository;

import org.example.model.Teacher;

// Преподаватели в приложении только выбираются из списка — поэтому достаточно чтения
public interface TeacherRepository extends ReadRepository<Teacher> {
}
