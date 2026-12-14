package ru.vsu.university.domain;

public final class ResearchProject {
    private final long id;
    private final String code;
    private final String title;
    private final String departmentCode;
    private final long leaderTeacherId;

    public ResearchProject(long id, String code, String title, String departmentCode, long leaderTeacherId) {
        if (id <= 0 || leaderTeacherId <= 0) {
            throw new IllegalArgumentException("ID проекта и руководителя должны быть положительными");
        }
        this.id = id;
        this.code = requireText(code, "Код проекта").toUpperCase(java.util.Locale.ROOT);
        this.title = requireText(title, "Название проекта");
        this.departmentCode = requireText(departmentCode, "Кафедра").toUpperCase(java.util.Locale.ROOT);
        this.leaderTeacherId = leaderTeacherId;
    }

    private static String requireText(String text, String title) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(title + " не может быть пустым");
        return text.trim();
    }

    public long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getDepartmentCode() { return departmentCode; }
    public long getLeaderTeacherId() { return leaderTeacherId; }
}
