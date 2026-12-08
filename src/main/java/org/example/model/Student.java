package org.example.model;

// Модель: студент (строка таблицы students)
public class Student {

    private final int id;
    private final String name;
    private final int age;
    private final String phone;
    private final int groupId;
    private final String groupName;     // название группы (берём через JOIN)
    private final String language;      // язык группы (через JOIN) — нужен для фильтра

    public Student(int id, String name, int age, String phone, int groupId,
                   String groupName, String language) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.groupId = groupId;
        this.groupName = groupName;
        this.language = language;
    }

    // Короткий конструктор — для добавления/изменения, когда группа и язык не нужны
    public Student(int id, String name, int age, String phone, int groupId, String groupName) {
        this(id, name, age, phone, groupId, groupName, null);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public int getGroupId() { return groupId; }
    public String getGroupName() { return groupName; }
    public String getLanguage() { return language; }
}
