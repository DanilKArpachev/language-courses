package org.example.model;

import java.time.LocalDate;

// Модель: занятие (таблица lessons)
public class Lesson {

    private final int id;
    private final int groupId;
    private final String groupName;      // через JOIN с study_groups
    private final LocalDate date;
    private final String topic;
    private final String room;

    public Lesson(int id, int groupId, String groupName, LocalDate date, String topic, String room) {
        this.id = id;
        this.groupId = groupId;
        this.groupName = groupName;
        this.date = date;
        this.topic = topic;
        this.room = room;
    }

    public int getId() { return id; }
    public int getGroupId() { return groupId; }
    public String getGroupName() { return groupName; }
    public LocalDate getDate() { return date; }
    public String getTopic() { return topic; }
    public String getRoom() { return room; }
}
