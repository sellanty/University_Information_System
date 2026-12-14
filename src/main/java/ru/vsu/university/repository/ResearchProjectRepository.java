package ru.vsu.university.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ru.vsu.university.domain.ResearchProject;

public final class ResearchProjectRepository {
    private final Map<Long, ResearchProject> storage = new LinkedHashMap<>();
    private long nextId = 1;

    public ResearchProject create(String code, String title, String departmentCode, long leaderTeacherId) {
        ResearchProject result = new ResearchProject(nextId++, code, title, departmentCode, leaderTeacherId);
        storage.put(result.getId(), result);
        return result;
    }

    public Optional<ResearchProject> findById(long id) { return Optional.ofNullable(storage.get(id)); }
    public List<ResearchProject> findAll() { return new ArrayList<>(storage.values()); }
}
