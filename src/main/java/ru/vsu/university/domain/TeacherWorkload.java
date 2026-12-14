package ru.vsu.university.domain;

public record TeacherWorkload(long teacherId, String teacherName,
                              int plannedHours, int approvedHours,
                              int completedHours, int totalHours) { }
