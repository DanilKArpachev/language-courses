package org.example.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Паттерн OBSERVER — «издатель».
 * Общая часть для всех сервисов: хранит подписчиков и оповещает их об изменениях.
 * Вынесено в базовый класс, чтобы не повторять один и тот же код в каждом сервисе.
 */
public abstract class ObservableService {

    // CopyOnWriteArrayList — потокобезопасный список: подписчиков можно оповещать
    // из фонового потока, пока окно добавляет новых
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(DataChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    protected void notifyListeners() {
        for (DataChangeListener listener : listeners) {   // перебор for-each
            listener.onDataChanged();
        }
    }
}
