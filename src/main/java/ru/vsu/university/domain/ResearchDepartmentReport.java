package ru.vsu.university.domain;

import java.util.List;

public record ResearchDepartmentReport(String departmentCode, List<ResearchProjectSummary> rows,
                                       int projectCount, int participationCount) {
    public ResearchDepartmentReport {
        rows = List.copyOf(rows);
    }
}
