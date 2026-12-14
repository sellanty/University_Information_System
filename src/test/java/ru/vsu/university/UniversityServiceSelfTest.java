package ru.vsu.university;

import ru.vsu.university.domain.AssignmentStatus;
import ru.vsu.university.domain.DepartmentReport;
import ru.vsu.university.domain.TeachingAssignment;
import ru.vsu.university.domain.ParticipationRole;
import ru.vsu.university.domain.ResearchProject;
import ru.vsu.university.repository.ResearchProjectRepository;
import ru.vsu.university.repository.ParticipationRepository;
import ru.vsu.university.repository.AssignmentRepository;
import ru.vsu.university.repository.CourseRepository;
import ru.vsu.university.repository.TeacherRepository;
import ru.vsu.university.service.UniversityService;

/** Самопроверка без JUnit и сторонних библиотек. */
public final class UniversityServiceSelfTest {
    private static int passed;
    private UniversityServiceSelfTest() { }

    public static void main(String[] args) {
        UniversityService svc = new UniversityService(new TeacherRepository(),
                new CourseRepository(), new AssignmentRepository(),
                new ResearchProjectRepository(), new ParticipationRepository());
        svc.addTeacher("Иван Иванов", "Доцент", "K1");
        svc.addTeacher("Анна Смирнова", "Профессор", "K2");
        svc.addCourse("IT-01", "Основы Java", "K1");
        svc.addCourse("MATH-01", "Дискретная математика", "K2");
        check(svc.listTeachers().size() == 2, "Учёт преподавателей");
        check(svc.listCourses().size() == 2, "Учёт дисциплин");
        fails(() -> svc.addCourse("IT-01", "Дубликат", "K1"), "Проверка уникальности кода");
        fails(() -> svc.assignTeacher(1, 2, 12), "Проверка принадлежности кафедре");
        fails(() -> svc.assignTeacher(1, 1, 0), "Запрет нулевых часов");
        TeachingAssignment a = svc.assignTeacher(1, 1, 40);
        check(a.getStatus() == AssignmentStatus.PLANNED, "Статус нового назначения PLANNED");
        fails(() -> svc.assignTeacher(1, 1, 20), "Защита от двойного назначения");
        svc.approveAssignment(a.getId());
        check(a.getStatus() == AssignmentStatus.APPROVED, "Согласование");
        svc.completeAssignment(a.getId());
        check(a.getStatus() == AssignmentStatus.COMPLETED, "Завершение");
        fails(() -> svc.approveAssignment(a.getId()), "Запрет согласования завершенного");
        fails(() -> svc.cancelAssignment(a.getId()), "Запрет отмены завершенного");
        DepartmentReport report = svc.getDepartmentReport("K1");
        check(report.totalHours() == 40 && report.rows().get(0).completedHours() == 40,
                "Отчёт кафедры и сумма часов");
        TeachingAssignment b = svc.assignTeacher(2, 2, 30);
        svc.cancelAssignment(b.getId());
        check(b.getStatus() == AssignmentStatus.CANCELED, "Отмена планового назначения");
        check(svc.getDepartmentReport("K2").totalHours() == 0,
                "Отмененная нагрузка не учитывается в отчёте");
        fails(() -> svc.getTeacherWorkload(987), "Неизвестный преподаватель");
        svc.updateTeacher(1, "Иван Иванов-младший", "Ст. преподаватель");
        check(svc.listTeachers().get(0).getPosition().equals("Ст. преподаватель"),
                "Редактирование преподавателя");
        ResearchProject project = svc.addResearchProject("SCI-01", "Исследование алгоритмов", 1);
        check(svc.listResearchProjects().size() == 1, "UC12/14: создание и список научных проектов");
        check(project.getDepartmentCode().equals("K1"), "Кафедра проекта соответствует кафедре руководителя");
        check(svc.getProjectParticipants(project.getId()).size() == 1, "Руководитель автоматически включён в проект");
        check(svc.getProjectParticipants(project.getId()).get(0).getRole() == ParticipationRole.LEADER,
                "Руководитель имеет роль LEADER");
        fails(() -> svc.addResearchProject("SCI-01", "Дубль", 1), "Запрет одинакового кода проекта");
        fails(() -> svc.addResearchProject("SCI-02", "Без руководителя", 999), "Запрет неизвестного руководителя");
        fails(() -> svc.addProjectParticipant(project.getId(), 1), "Запрет повторного включения руководителя");
        fails(() -> svc.addProjectParticipant(project.getId(), 2), "Участники должны относиться к кафедре проекта");
        fails(() -> svc.addProjectParticipant(999, 1), "Проверка неизвестного проекта");
        svc.addTeacher("Павел Преподаватель", "Доцент", "K1");
        var member = svc.addProjectParticipant(project.getId(), 3);
        check(member.getRole() == ParticipationRole.MEMBER, "UC13: роль участника MEMBER");
        check(svc.getProjectParticipants(project.getId()).size() == 2, "UC13: участник добавлен");
        fails(() -> svc.addProjectParticipant(project.getId(), 3), "Запрет дублирования участия");
        check(svc.getTeacherResearchProjects(3).size() == 1, "UC15: проекты преподавателя");
        check(svc.getTeacherResearchProjects(2).isEmpty(), "UC15: у постороннего преподавателя нет проектов");
        fails(() -> svc.getTeacherResearchProjects(999), "Запрет неизвестного преподавателя при поиске проектов");
        check(svc.getResearchDepartmentReport("K1").projectCount() == 1
                        && svc.getResearchDepartmentReport("K1").participationCount() == 2,
                "UC16: отчёт по научной деятельности и числу участников");
        check(svc.getResearchDepartmentReport("K2").projectCount() == 0, "Пустой научный отчёт кафедры");
        fails(() -> svc.getResearchDepartmentReport("  "), "Запрет пустого кода кафедры");
        System.out.println("ИТОГ: " + passed + " проверок успешно");
    }

    private static void check(boolean condition, String title) {
        if (!condition) throw new AssertionError(title);
        passed++;
        System.out.println("[OK] " + title);
    }

    private static void fails(Runnable action, String title) {
        try { action.run(); throw new AssertionError("Ожидалась ошибка: " + title); }
        catch (IllegalArgumentException | IllegalStateException expected) { check(true, title); }
    }
}
