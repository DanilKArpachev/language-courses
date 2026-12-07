package org.example.model;

// Модель: студент (строка таблицы students)
public class Student {

    private final int id;
    private final String name;
    private final int age;
    private final String phone;
    private final int groupId;
    private final String groupName; // название группы (берём через JOIN)

    public Student(int id, String name, int age, String phone, int groupId, String groupName) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.groupId = groupId;
        this.groupName = groupName;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public int getGroupId() { return groupId; }
    public String getGroupName() { return groupName; }
}
