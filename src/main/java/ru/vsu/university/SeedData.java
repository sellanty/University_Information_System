package ru.vsu.university;

import ru.vsu.university.service.UniversityService;

public final class SeedData {
    private SeedData() { }

    public static void populate(UniversityService service) {
        service.addTeacher("Иванов Александр Сергеевич", "Доцент", "КИС");
        service.addTeacher("Петрова Елена Викторовна", "Старший преподаватель", "КИС");
        service.addTeacher("Смирнов Дмитрий Андреевич", "Профессор", "КМ");
        service.addCourse("SE-101", "Алгоритмы и структуры данных", "КИС");
        service.addCourse("SE-202", "Базы данных", "КИС");
        service.addCourse("MATH-101", "Дискретная математика", "КМ");
        service.assignTeacher(1, 1, 72);
        service.assignTeacher(2, 2, 54);
        var project = service.addResearchProject("R-2026-01", "Интеллектуальные образовательные системы", 1);
        service.addProjectParticipant(project.getId(), 2);
    }
}
