package org.example.repository;

import org.example.repository.postgres.PgGroupRepository;
import org.example.repository.postgres.PgLessonRepository;
import org.example.repository.postgres.PgStudentRepository;
import org.example.repository.postgres.PgTeacherRepository;

/**
 * Паттерн FACTORY: одно место, где решается, какая реализация репозиториев используется.
 * Остальной код просит «дай репозиторий студентов» и получает интерфейс StudentRepository,
 * не зная, что внутри PostgreSQL. Чтобы перейти, например, на MySQL или на тестовые данные
 * в памяти, достаточно поменять только этот класс.
 */
public final class RepositoryFactory {

    private RepositoryFactory() {}

    public static StudentRepository createStudentRepository() {
        return new PgStudentRepository();
    }

    public static GroupRepository createGroupRepository() {
        return new PgGroupRepository();
    }

    public static TeacherRepository createTeacherRepository() {
        return new PgTeacherRepository();
    }

    public static LessonRepository createLessonRepository() {
        return new PgLessonRepository();
    }
}
