package ru.vsu.university.domain;

public final class Course {
    private final long id;
    private final String code;
    private final String title;
    private final String departmentCode;

    public Course(long id, String code, String title, String departmentCode) {
        if (id <= 0) throw new IllegalArgumentException("ID дисциплины должен быть положительным");
        this.id = id;
        this.code = requireText(code, "Код дисциплины").toUpperCase();
        this.title = requireText(title, "Название дисциплины");
        this.departmentCode = requireText(departmentCode, "Код кафедры").toUpperCase();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " не может быть пустым");
        return value.trim();
    }

    public long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getDepartmentCode() { return departmentCode; }
}
