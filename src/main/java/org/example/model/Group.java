package org.example.model;

// Модель: учебная группа (таблица study_groups)
public class Group {

    private final int id;
    private final String name;
    private final String language;
    private final String level;          // A1, A2, B1, B2, C1
    private final int teacherId;
    private final String teacherName;    // через JOIN с teachers
    private final int studentsCount;     // сколько студентов в группе (COUNT)

    public Group(int id, String name, String language, String level,
                 int teacherId, String teacherName, int studentsCount) {
        this.id = id;
        this.name = name;
        this.language = language;
        this.level = level;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.studentsCount = studentsCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLanguage() { return language; }
    public String getLevel() { return level; }
    public int getTeacherId() { return teacherId; }
    public String getTeacherName() { return teacherName; }
    public int getStudentsCount() { return studentsCount; }

    // Так группа выглядит в выпадающем списке
    @Override
    public String toString() {
        return name + " (" + language + ", " + level + ")";
    }
}
