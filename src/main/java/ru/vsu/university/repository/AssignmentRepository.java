package ru.vsu.university.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ru.vsu.university.domain.TeachingAssignment;

public final class AssignmentRepository {
    private final Map<Long, TeachingAssignment> storage = new LinkedHashMap<>();
    private long nextId = 1;

    public TeachingAssignment create(long teacherId, long courseId, int hours) {
        TeachingAssignment assignment = new TeachingAssignment(nextId++, teacherId, courseId, hours);
        storage.put(assignment.getId(), assignment);
        return assignment;
    }

    public Optional<TeachingAssignment> findById(long id) { return Optional.ofNullable(storage.get(id)); }
    public List<TeachingAssignment> findAll() { return new ArrayList<>(storage.values()); }

    public List<TeachingAssignment> findByTeacherId(long teacherId) {
        return storage.values().stream().filter(a -> a.getTeacherId() == teacherId).toList();
    }
}
