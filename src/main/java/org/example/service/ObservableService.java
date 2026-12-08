package org.example.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Паттерн OBSERVER — «издатель».
 * Общая часть для всех сервисов: хранит подписчиков и оповещает их об изменениях.
 * Вынесено в базовый класс, чтобы не повторять один и тот же код в каждом сервисе.
 */
public abstract class ObservableService {

    private final List<DataChangeListener> listeners = new ArrayList<>();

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
