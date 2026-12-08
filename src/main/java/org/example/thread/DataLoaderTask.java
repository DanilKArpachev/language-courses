package org.example.thread;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

/**
 * МНОГОПОТОЧНОСТЬ: задача загрузки данных в отдельном потоке (реализует Runnable).
 *
 * Запрос к базе может занять время. Если выполнять его в потоке интерфейса (EDT),
 * окно «зависнет». Поэтому загрузка идёт в фоновом потоке, а результат
 * (успех или ошибка) передаётся обратно в поток интерфейса через SwingUtilities.invokeLater.
 */
public class DataLoaderTask implements Runnable {

    // Действие, которое нужно выполнить в фоне (может выбросить исключение)
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    private final Action action;
    private final Runnable onSuccess;
    private final Consumer<Exception> onError;

    public DataLoaderTask(Action action, Runnable onSuccess, Consumer<Exception> onError) {
        this.action = action;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    public void run() {
        try {
            action.run();                                        // фоновый поток
            SwingUtilities.invokeLater(onSuccess);               // → поток интерфейса
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> onError.accept(e)); // → поток интерфейса
        }
    }

    // Удобный запуск: создать поток с понятным именем и стартовать его
    public static Thread start(String threadName, Action action, Runnable onSuccess, Consumer<Exception> onError) {
        Thread thread = new Thread(new DataLoaderTask(action, onSuccess, onError), threadName);
        thread.setDaemon(true);   // поток не мешает закрытию программы
        thread.start();
        return thread;
    }
}
