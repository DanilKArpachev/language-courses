package org.example.repository;

import java.sql.SQLException;

/**
 * Полный набор CRUD-операций: чтение (из ReadRepository) + добавление, изменение, удаление.
 * T — тип модели: Student, Group, Lesson.
 */
public interface CrudRepository<T> extends ReadRepository<T> {

    void add(T item) throws SQLException;        // CREATE

    void update(T item) throws SQLException;     // UPDATE

    void delete(int id) throws SQLException;     // DELETE
}
