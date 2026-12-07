package org.example.service;

import org.example.model.Group;
import org.example.repository.GroupRepository;

import java.sql.SQLException;
import java.util.List;

// Бизнес-логика по группам (пока — список групп для формы студента;
// полноценный CRUD групп добавится на этапе с вкладкой «Группы»)
public class GroupService {

    private final GroupRepository repository;

    public GroupService(GroupRepository repository) {
        this.repository = repository;
    }

    public List<Group> getAll() throws SQLException {
        return repository.findAll();
    }
}
