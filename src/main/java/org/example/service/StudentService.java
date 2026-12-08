package org.example.service;

import org.example.model.Student;
import org.example.repository.StudentRepository;
import org.example.service.sort.SortStrategy;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Бизнес-логика по студентам.
 *
 * - Хранит загруженных студентов в КОЛЛЕКЦИЯХ (Map — кэш по ID, List — для таблицы).
 * - Проверяет данные перед сохранением (бизнес-правила).
 * - Работает с базой только через интерфейс StudentRepository (принцип D из SOLID).
 * - Оповещает подписчиков об изменениях (паттерн OBSERVER).
 *
 * Интерфейс (окно, кнопки) про SQL ничего не знает — он вызывает методы сервиса.
 */
public class StudentService {

    public static final int MIN_AGE = 7;
    public static final int MAX_AGE = 100;

    private final StudentRepository repository;

    // Кэш: ID → студент. LinkedHashMap сохраняет порядок, в котором пришли данные из базы.
    // Нужен, чтобы быстро найти студента по ID (Edit, Delete) без лишнего запроса в базу.
    private final Map<Integer, Student> cache = new LinkedHashMap<>();

    // Подписчики (Observer): кому сообщать, что данные изменились
    private final List<DataChangeListener> listeners = new ArrayList<>();

    // Репозиторий передаётся снаружи (внедрение зависимости), сервис не создаёт его сам
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    // ===================== Observer =====================

    public void addListener(DataChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (DataChangeListener listener : listeners) {   // перебор for-each
            listener.onDataChanged();
        }
    }

    // ===================== Чтение =====================

    // Загрузить всех студентов из базы в кэш и оповестить подписчиков
    public void reload() throws SQLException {
        List<Student> fromDb = repository.findAll();
        cache.clear();
        for (Student s : fromDb) {
            cache.put(s.getId(), s);
        }
        notifyListeners();
    }

    // Все студенты из кэша (копия списка, чтобы снаружи не испортили кэш)
    public List<Student> getAll() {
        return new ArrayList<>(cache.values());
    }

    // Быстрый поиск по ID через Map — без обращения к базе
    public Student findById(int id) {
        return cache.get(id);
    }

    public int count() {
        return cache.size();
    }

    // Уникальные языки, которые изучают студенты (для фильтра).
    // Set не хранит повторов, а TreeSet ещё и сортирует по алфавиту.
    public Set<String> getLanguages() {
        Set<String> languages = new TreeSet<>();
        for (Student s : cache.values()) {
            if (s.getLanguage() != null) {
                languages.add(s.getLanguage());
            }
        }
        return languages;
    }

    /**
     * Поиск + фильтр + сортировка по данным из кэша (без запроса в базу).
     * @param text     часть имени или телефона ("" — без поиска)
     * @param language язык (null — все языки)
     * @param strategy способ сортировки (паттерн Strategy)
     */
    public List<Student> search(String text, String language, SortStrategy strategy) {
        String query = text == null ? "" : text.trim().toLowerCase();
        List<Student> result = new ArrayList<>();

        for (Student s : cache.values()) {
            boolean textOk = query.isEmpty()
                    || s.getName().toLowerCase().contains(query)
                    || (s.getPhone() != null && s.getPhone().contains(query));
            boolean languageOk = language == null || language.equals(s.getLanguage());
            if (textOk && languageOk) {
                result.add(s);
            }
        }
        return strategy == null ? result : strategy.sort(result);
    }

    // ===================== Изменение =====================

    public void add(String name, int age, String phone, int groupId)
            throws ValidationException, SQLException {
        validate(name, age, phone, groupId);
        repository.add(new Student(0, name.trim(), age, phone.trim(), groupId, null));
        reload();   // перечитываем из базы (получаем новый ID) и оповещаем подписчиков
    }

    public void update(int id, String name, int age, String phone, int groupId)
            throws ValidationException, SQLException {
        if (!cache.containsKey(id)) {
            throw new ValidationException("Студент с ID " + id + " не найден. Обновите список.");
        }
        validate(name, age, phone, groupId);
        repository.update(new Student(id, name.trim(), age, phone.trim(), groupId, null));
        reload();
    }

    public void delete(int id) throws SQLException {
        repository.delete(id);

        // Удаляем студента из кэша через Iterator — безопасное удаление во время перебора
        Iterator<Map.Entry<Integer, Student>> iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getKey() == id) {
                iterator.remove();
                break;
            }
        }
        notifyListeners();
    }

    // ===================== Бизнес-правила =====================

    private void validate(String name, int age, String phone, int groupId) throws ValidationException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Введите имя студента.");
        }
        if (phone == null || phone.isBlank()) {
            throw new ValidationException("Введите телефон.");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new ValidationException("Возраст должен быть от " + MIN_AGE + " до " + MAX_AGE + " лет.");
        }
        if (groupId <= 0) {
            throw new ValidationException("Выберите группу.");
        }
    }
}
