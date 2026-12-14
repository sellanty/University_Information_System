package ru.vsu.university;

import ru.vsu.university.domain.DepartmentReport;
import ru.vsu.university.domain.TeacherWorkload;
import ru.vsu.university.domain.TeachingAssignment;
import ru.vsu.university.domain.ResearchProject;
import ru.vsu.university.domain.ResearchDepartmentReport;
import ru.vsu.university.repository.AssignmentRepository;
import ru.vsu.university.repository.CourseRepository;
import ru.vsu.university.repository.TeacherRepository;
import ru.vsu.university.repository.ResearchProjectRepository;
import ru.vsu.university.repository.ParticipationRepository;
import ru.vsu.university.service.UniversityService;
import ru.vsu.university.ui.ConsoleUI;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        UniversityService service = new UniversityService(new TeacherRepository(),
                new CourseRepository(), new AssignmentRepository(),
                new ResearchProjectRepository(), new ParticipationRepository());
        SeedData.populate(service);
        if (args.length > 0 && "--demo".equals(args[0])) {
            runDemo(service);
        } else {
            new ConsoleUI(service).run();
        }
    }

    public static void runDemo(UniversityService service) {
        System.out.println("===============================================");
        System.out.println(" УНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА");
        System.out.println(" Демонстрация согласованных UML-сценариев");
        System.out.println("===============================================");
        System.out.println("Исходные данные: 3 преподавателя, 3 дисциплины, 2 назначения, 1 научный проект");
        System.out.println("\n[UC06] Методист назначает нагрузку (72 ч)");
        TeachingAssignment assignment = service.assignTeacher(1, 2, 72);
        print(assignment);
        System.out.println("\n[UC08] Зав. кафедрой согласует назначение");
        service.approveAssignment(assignment.getId());
        print(assignment);
        System.out.println("\n[UC09] Преподаватель отмечает выполнение");
        service.completeAssignment(assignment.getId());
        print(assignment);
        System.out.println("\n[UC11] Сводная нагрузка кафедры КИС");
        DepartmentReport report = service.getDepartmentReport("КИС");
        for (TeacherWorkload row : report.rows()) {
            System.out.printf("- %-27s | план %3d | согласовано %3d | выполнено %3d | всего %3d ч%n",
                    row.teacherName(), row.plannedHours(), row.approvedHours(),
                    row.completedHours(), row.totalHours());
        }
        System.out.println("ИТОГО ПО КАФЕДРЕ: " + report.totalHours() + " ч");
        System.out.println("\n[UC14] Список научных проектов");
        for (ResearchProject p : service.listResearchProjects()) {
            System.out.printf("- %s: %s (%d участников)%n", p.getCode(), p.getTitle(),
                    service.getProjectParticipants(p.getId()).size());
        }
        System.out.println("\n[UC12] Зав. кафедрой регистрирует новый научный проект");
        ResearchProject newProject = service.addResearchProject("R-2026-02", "Цифровые сервисы университета", 2);
        System.out.println("Научный проект: " + newProject.getCode() + ", руководитель ID=" + newProject.getLeaderTeacherId());
        System.out.println("\n[UC13] Включение преподавателя в проект");
        service.addProjectParticipant(newProject.getId(), 1);
        System.out.println("Участников проекта: " + service.getProjectParticipants(newProject.getId()).size());
        System.out.println("\n[UC15] Проекты преподавателя ID=1");
        for (ResearchProject project : service.getTeacherResearchProjects(1)) {
            System.out.println("- " + project.getCode() + ": " + project.getTitle());
        }
        System.out.println("\n[UC16] Отчёт о научной деятельности кафедры КИС");
        ResearchDepartmentReport research = service.getResearchDepartmentReport("КИС");
        System.out.printf("Проектов: %d; назначений участия: %d%n", research.projectCount(), research.participationCount());
        System.out.println("\nДемонстрационные сценарии завершены успешно.");
    }

    private static void print(TeachingAssignment assignment) {
        System.out.printf("Назначение #%d: преподаватель %d, дисциплина %d, часы %d, статус %s%n",
                assignment.getId(), assignment.getTeacherId(), assignment.getCourseId(),
                assignment.getHours(), assignment.getStatus());
    }
}
