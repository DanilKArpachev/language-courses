package org.example.repository;

import org.example.model.Student;

// Репозиторий студентов. Остальной код зависит от этого интерфейса,
// а не от PostgreSQL (принцип D из SOLID — Dependency Inversion).
public interface StudentRepository extends CrudRepository<Student> {
}
