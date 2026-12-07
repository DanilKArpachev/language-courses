package org.example.repository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Чтение данных из хранилища.
 * Отдельный маленький интерфейс (принцип I из SOLID — Interface Segregation):
 * репозиторию, который умеет только читать, не нужно реализовывать add/update/delete.
 */
public interface ReadRepository<T> {

    List<T> findAll() throws SQLException;

    Optional<T> findById(int id) throws SQLException;
}
