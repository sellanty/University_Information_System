package ru.vsu.university.domain;

import java.util.List;

public record DepartmentReport(String departmentCode, List<TeacherWorkload> rows, int totalHours) {
    public DepartmentReport {
        rows = List.copyOf(rows);
    }
}
