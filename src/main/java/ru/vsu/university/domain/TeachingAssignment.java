package ru.vsu.university.domain;

public final class TeachingAssignment {
    private final long id;
    private final long teacherId;
    private final long courseId;
    private final int hours;
    private AssignmentStatus status;

    public TeachingAssignment(long id, long teacherId, long courseId, int hours) {
        if (id <= 0 || teacherId <= 0 || courseId <= 0 || hours <= 0) {
            throw new IllegalArgumentException("ID и количество часов должны быть положительными");
        }
        this.id = id;
        this.teacherId = teacherId;
        this.courseId = courseId;
        this.hours = hours;
        this.status = AssignmentStatus.PLANNED;
    }

    public void approve() {
        if (status != AssignmentStatus.PLANNED) {
            throw new IllegalStateException("Согласовать можно только запланированную нагрузку");
        }
        status = AssignmentStatus.APPROVED;
    }

    public void complete() {
        if (status != AssignmentStatus.APPROVED) {
            throw new IllegalStateException("Завершить можно только согласованную нагрузку");
        }
        status = AssignmentStatus.COMPLETED;
    }

    public void cancel() {
        if (status != AssignmentStatus.PLANNED && status != AssignmentStatus.APPROVED) {
            throw new IllegalStateException("Отменить можно только плановую или согласованную нагрузку");
        }
        status = AssignmentStatus.CANCELED;
    }

    public long getId() { return id; }
    public long getTeacherId() { return teacherId; }
    public long getCourseId() { return courseId; }
    public int getHours() { return hours; }
    public AssignmentStatus getStatus() { return status; }
}
