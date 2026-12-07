package org.example.service;

/**
 * Паттерн OBSERVER — «подписчик».
 * Кто хочет узнавать об изменении данных (таблица, счётчик, статистика),
 * реализует этот интерфейс и подписывается на сервис через addListener(...).
 */
public interface DataChangeListener {

    void onDataChanged();
}
