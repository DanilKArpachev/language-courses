package org.example.thread;

import org.example.service.StatsService;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

/**
 * МНОГОПОТОЧНОСТЬ: фоновое автообновление статистики (реализует Runnable).
 *
 * Работает в отдельном потоке всё время, пока открыта программа:
 * считает статистику, передаёт её в окно и засыпает на N секунд.
 * Если данные изменили в другом месте (например, в pgAdmin), цифры обновятся сами.
 */
public class AutoRefreshTask implements Runnable {

    private final StatsService statsService;
    private final Consumer<StatsService.Stats> onUpdate;
    private final Consumer<String> onError;
    private final int intervalSeconds;

    // volatile — чтобы изменение флага из другого потока было сразу видно этому потоку
    private volatile boolean running = true;
    private Thread thread;

    public AutoRefreshTask(StatsService statsService, int intervalSeconds,
                           Consumer<StatsService.Stats> onUpdate, Consumer<String> onError) {
        this.statsService = statsService;
        this.intervalSeconds = intervalSeconds;
        this.onUpdate = onUpdate;
        this.onError = onError;
    }

    public void start() {
        thread = new Thread(this, "stats-auto-refresh");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void run() {
        while (running) {
            try {
                StatsService.Stats stats = statsService.collect();          // фоновый поток
                SwingUtilities.invokeLater(() -> onUpdate.accept(stats));   // → поток интерфейса
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e.getMessage()));
            }
            try {
                Thread.sleep(intervalSeconds * 1000L);
            } catch (InterruptedException e) {
                // разбудили раньше срока: либо «Обновить сейчас», либо остановка (running = false)
            }
        }
    }

    // Обновить немедленно, не дожидаясь конца паузы
    public void refreshNow() {
        if (thread != null) thread.interrupt();
    }

    // Остановить поток (при закрытии окна)
    public void stop() {
        running = false;
        if (thread != null) thread.interrupt();
    }
}
