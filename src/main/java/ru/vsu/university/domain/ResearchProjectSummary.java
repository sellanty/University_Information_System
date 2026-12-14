package ru.vsu.university.domain;

public record ResearchProjectSummary(long projectId, String projectCode,
                                     String title, long leaderTeacherId,
                                     int participantCount) { }
