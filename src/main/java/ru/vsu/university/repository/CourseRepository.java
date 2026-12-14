package ru.vsu.university.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ru.vsu.university.domain.Course;

public final class CourseRepository {
    private final Map<Long, Course> storage = new LinkedHashMap<>();
    private long nextId = 1;

    public Course create(String code, String title, String departmentCode) {
        Course course = new Course(nextId++, code, title, departmentCode);
        storage.put(course.getId(), course);
        return course;
    }

    public Optional<Course> findById(long id) { return Optional.ofNullable(storage.get(id)); }
    public List<Course> findAll() { return new ArrayList<>(storage.values()); }
}
