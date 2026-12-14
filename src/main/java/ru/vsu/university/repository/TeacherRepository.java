package ru.vsu.university.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ru.vsu.university.domain.Teacher;

public final class TeacherRepository {
    private final Map<Long, Teacher> storage = new LinkedHashMap<>();
    private long nextId = 1;

    public Teacher create(String fullName, String position, String departmentCode) {
        Teacher teacher = new Teacher(nextId++, fullName, position, departmentCode);
        storage.put(teacher.getId(), teacher);
        return teacher;
    }

    public Optional<Teacher> findById(long id) { return Optional.ofNullable(storage.get(id)); }
    public List<Teacher> findAll() { return new ArrayList<>(storage.values()); }
}
