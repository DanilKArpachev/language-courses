package org.example.model;

// Модель: преподаватель (таблица teachers)
public class Teacher {

    private final int id;
    private final String name;
    private final String language;
    private final String phone;

    public Teacher(int id, String name, String language, String phone) {
        this.id = id;
        this.name = name;
        this.language = language;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLanguage() { return language; }
    public String getPhone() { return phone; }

    // Так преподаватель выглядит в выпадающем списке
    @Override
    public String toString() {
        return name + " (" + language + ")";
    }
}
