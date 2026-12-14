package ru.vsu.university.domain;

public final class ProjectParticipation {
    private final long id;
    private final long projectId;
    private final long teacherId;
    private final ParticipationRole role;

    public ProjectParticipation(long id, long projectId, long teacherId, ParticipationRole role) {
        if (id <= 0 || projectId <= 0 || teacherId <= 0) {
            throw new IllegalArgumentException("ID участия, проекта и преподавателя должны быть положительными");
        }
        if (role == null) throw new IllegalArgumentException("Роль участника не задана");
        this.id = id;
        this.projectId = projectId;
        this.teacherId = teacherId;
        this.role = role;
    }

    public long getId() { return id; }
    public long getProjectId() { return projectId; }
    public long getTeacherId() { return teacherId; }
    public ParticipationRole getRole() { return role; }
}
