package ru.vsu.university.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ru.vsu.university.domain.ParticipationRole;
import ru.vsu.university.domain.ProjectParticipation;

public final class ParticipationRepository {
    private final Map<Long, ProjectParticipation> storage = new LinkedHashMap<>();
    private long nextId = 1;

    public ProjectParticipation create(long projectId, long teacherId, ParticipationRole role) {
        ProjectParticipation item = new ProjectParticipation(nextId++, projectId, teacherId, role);
        storage.put(item.getId(), item);
        return item;
    }

    public List<ProjectParticipation> findByProjectId(long projectId) {
        List<ProjectParticipation> result = new ArrayList<>();
        for (ProjectParticipation item : storage.values()) if (item.getProjectId() == projectId) result.add(item);
        return result;
    }

    public List<ProjectParticipation> findByTeacherId(long teacherId) {
        List<ProjectParticipation> result = new ArrayList<>();
        for (ProjectParticipation item : storage.values()) if (item.getTeacherId() == teacherId) result.add(item);
        return result;
    }
}
