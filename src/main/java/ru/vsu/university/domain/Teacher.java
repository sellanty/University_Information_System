package ru.vsu.university.domain;

public final class Teacher {
    private final long id;
    private String fullName;
    private String position;
    private final String departmentCode;

    public Teacher(long id, String fullName, String position, String departmentCode) {
        if (id <= 0) throw new IllegalArgumentException("ID преподавателя должен быть положительным");
        this.id = id;
        this.departmentCode = requireText(departmentCode, "Код кафедры").toUpperCase();
        updateProfile(fullName, position);
    }

    public void updateProfile(String fullName, String position) {
        this.fullName = requireText(fullName, "ФИО");
        this.position = requireText(position, "Должность");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " не может быть пустым");
        return value.trim();
    }

    public long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPosition() { return position; }
    public String getDepartmentCode() { return departmentCode; }
}
