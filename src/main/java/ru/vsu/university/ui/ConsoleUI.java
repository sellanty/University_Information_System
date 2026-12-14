package ru.vsu.university.ui;

import java.util.List;
import java.util.Scanner;
import ru.vsu.university.domain.Course;
import ru.vsu.university.domain.DepartmentReport;
import ru.vsu.university.domain.Teacher;
import ru.vsu.university.domain.TeacherWorkload;
import ru.vsu.university.domain.TeachingAssignment;
import ru.vsu.university.domain.ResearchProject;
import ru.vsu.university.domain.ResearchDepartmentReport;
import ru.vsu.university.domain.ResearchProjectSummary;
import ru.vsu.university.domain.ProjectParticipation;
import ru.vsu.university.service.UniversityService;

/** Демонстрационные роли, без аутентификации. Данные хранятся только в памяти. */
public final class ConsoleUI {
    private final UniversityService service;
    private final Scanner input;

    public ConsoleUI(UniversityService service) {
        this.service = service;
        this.input = new Scanner(System.in);
    }

    public void run() {
        System.out.println("\nУНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА");
        System.out.println("Учёт преподавателей и учебной нагрузки · демонстрационный режим");
        while (true) {
            System.out.println("\nВыберите роль: 1 — Методист | 2 — Зав. кафедрой | 3 — Преподаватель | 0 — Выход");
            int role = readInt("Роль: ");
            if (role == 0) { System.out.println("До свидания!"); return; }
            try {
                switch (role) {
                    case 1 -> methodistMenu();
                    case 2 -> headMenu();
                    case 3 -> teacherMenu();
                    default -> System.out.println("Неизвестная роль");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void methodistMenu() {
        while (true) {
            System.out.println("\nМЕТОДИСТ: 1-Преподаватели 2-Добавить 3-Изменить 4-Дисциплины 5-Добавить дисциплину");
            System.out.println("          6-Назначить нагрузку 7-Все назначения 8-Отчёт кафедры 9-Научные проекты 0-Назад");
            int action = readInt("Действие: ");
            if (action == 0) return;
            try {
                switch (action) {
                    case 1 -> listTeachers();
                    case 2 -> addTeacher();
                    case 3 -> updateTeacher();
                    case 4 -> listCourses();
                    case 5 -> addCourse();
                    case 6 -> addAssignment();
                    case 7 -> listAssignments();
                    case 8 -> showDepartmentReport();
                    case 9 -> listResearchProjects();
                    default -> System.out.println("Неизвестное действие");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void headMenu() {
        while (true) {
            System.out.println("\nЗАВ. КАФЕДРОЙ: 1-Назначения 2-Согласовать 3-Отменить 4-Отчёт");
            System.out.println("               5-Создать научный проект 6-Включить участника 7-Проекты 8-Научный отчёт 0-Назад");
            int action = readInt("Действие: ");
            if (action == 0) return;
            try {
                switch (action) {
                    case 1 -> listAssignments();
                    case 2 -> approveAssignment();
                    case 3 -> cancelAssignment();
                    case 4 -> showDepartmentReport();
                    case 5 -> addResearchProject();
                    case 6 -> addProjectParticipant();
                    case 7 -> listResearchProjects();
                    case 8 -> showResearchReport();
                    default -> System.out.println("Неизвестное действие");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void teacherMenu() {
        listTeachers();
        long teacherId = readLong("Ваш ID преподавателя (демо): ");
        if (service.listTeachers().stream().noneMatch(t -> t.getId() == teacherId)) {
            System.out.println("Преподаватель не найден"); return;
        }
        while (true) {
            System.out.println("\nПРЕПОДАВАТЕЛЬ: 1-Моя нагрузка 2-Отметить выполнение 3-Научные проекты 4-Мои проекты 0-Назад");
            int action = readInt("Действие: ");
            if (action == 0) return;
            try {
                switch (action) {
                    case 1 -> showTeacherWorkload(teacherId);
                    case 2 -> completeOwnAssignment(teacherId);
                    case 3 -> listResearchProjects();
                    case 4 -> showMyResearchProjects(teacherId);
                    default -> System.out.println("Неизвестное действие");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    public void listTeachers() {
        System.out.println("\nПРЕПОДАВАТЕЛИ:");
        for (Teacher t : service.listTeachers()) {
            System.out.printf("%d | %s | %s | кафедра %s%n", t.getId(), t.getFullName(),
                    t.getPosition(), t.getDepartmentCode());
        }
    }

    public void addTeacher() {
        Teacher t = service.addTeacher(readText("ФИО: "), readText("Должность: "), readText("Кафедра: "));
        System.out.println("Создан преподаватель ID=" + t.getId());
    }

    public void updateTeacher() {
        long id = readLong("ID преподавателя: ");
        Teacher t = service.updateTeacher(id, readText("Новое ФИО: "), readText("Новая должность: "));
        System.out.println("Данные обновлены: " + t.getFullName());
    }

    public void listCourses() {
        System.out.println("\nДИСЦИПЛИНЫ:");
        for (Course c : service.listCourses()) {
            System.out.printf("%d | %s | %s | кафедра %s%n", c.getId(), c.getCode(),
                    c.getTitle(), c.getDepartmentCode());
        }
    }

    public void addCourse() {
        Course c = service.addCourse(readText("Код: "), readText("Название: "), readText("Кафедра: "));
        System.out.println("Создана дисциплина ID=" + c.getId());
    }

    public void addAssignment() {
        listTeachers();
        listCourses();
        long teacherId = readLong("ID преподавателя: ");
        long courseId = readLong("ID дисциплины: ");
        int hours = readInt("Часов: ");
        TeachingAssignment a = service.assignTeacher(teacherId, courseId, hours);
        System.out.println("Нагрузка назначена: ID=" + a.getId() + ", статус=" + a.getStatus());
    }

    public void listAssignments() {
        System.out.println("\nНАЗНАЧЕНИЯ:");
        for (TeachingAssignment a : service.listAssignments()) {
            System.out.printf("%d | преподаватель %d | дисциплина %d | %d ч | %s%n",
                    a.getId(), a.getTeacherId(), a.getCourseId(), a.getHours(), a.getStatus());
        }
    }

    public void approveAssignment() {
        long id = readLong("ID назначения для согласования: ");
        System.out.println("Статус: " + service.approveAssignment(id).getStatus());
    }

    public void cancelAssignment() {
        long id = readLong("ID назначения для отмены: ");
        System.out.println("Статус: " + service.cancelAssignment(id).getStatus());
    }

    public void showTeacherWorkload(long teacherId) {
        List<TeachingAssignment> assignments = service.getTeacherWorkload(teacherId);
        System.out.println("Нагрузка преподавателя ID=" + teacherId);
        for (TeachingAssignment a : assignments) {
            System.out.printf("Назначение %d | дисциплина %d | %d ч | %s%n",
                    a.getId(), a.getCourseId(), a.getHours(), a.getStatus());
        }
    }

    public void completeOwnAssignment(long teacherId) {
        long assignmentId = readLong("ID выполненного назначения: ");
        boolean isOwn = service.getTeacherWorkload(teacherId).stream().anyMatch(a -> a.getId() == assignmentId);
        if (!isOwn) throw new IllegalArgumentException("Можно завершать только собственную нагрузку");
        System.out.println("Статус: " + service.completeAssignment(assignmentId).getStatus());
    }

    public void showDepartmentReport() {
        String departmentCode = readText("Код кафедры: ");
        DepartmentReport report = service.getDepartmentReport(departmentCode);
        System.out.println("\nОТЧЁТ КАФЕДРЫ " + report.departmentCode());
        for (TeacherWorkload row : report.rows()) {
            System.out.printf("%s: план %d | согласовано %d | выполнено %d | всего %d ч%n",
                    row.teacherName(), row.plannedHours(), row.approvedHours(),
                    row.completedHours(), row.totalHours());
        }
        System.out.println("СУММАРНО: " + report.totalHours() + " ч");
    }


    public void addResearchProject() {
        listTeachers();
        String code = readText("Код научного проекта: ");
        String title = readText("Название: ");
        long leaderId = readLong("ID научного руководителя: ");
        ResearchProject project = service.addResearchProject(code, title, leaderId);
        System.out.println("Зарегистрирован проект ID=" + project.getId() + " (" + project.getCode() + ")");
    }

    public void addProjectParticipant() {
        listResearchProjects();
        listTeachers();
        long projectId = readLong("ID научного проекта: ");
        long teacherId = readLong("ID преподавателя: ");
        ProjectParticipation participation = service.addProjectParticipant(projectId, teacherId);
        System.out.println("Добавлен участник ID=" + participation.getId() + ", роль=" + participation.getRole());
    }

    public void listResearchProjects() {
        System.out.println("\nНАУЧНЫЕ ПРОЕКТЫ:");
        for (ResearchProject project : service.listResearchProjects()) {
            System.out.printf("%d | %s | %s | кафедра %s | руководитель ID=%d | участников %d%n",
                    project.getId(), project.getCode(), project.getTitle(), project.getDepartmentCode(),
                    project.getLeaderTeacherId(), service.getProjectParticipants(project.getId()).size());
        }
    }

    public void showMyResearchProjects(long teacherId) {
        System.out.println("\nНАУЧНЫЕ ПРОЕКТЫ ПРЕПОДАВАТЕЛЯ ID=" + teacherId);
        for (ResearchProject project : service.getTeacherResearchProjects(teacherId)) {
            System.out.println("- " + project.getCode() + " | " + project.getTitle());
        }
    }

    public void showResearchReport() {
        String departmentCode = readText("Код кафедры: ");
        ResearchDepartmentReport report = service.getResearchDepartmentReport(departmentCode);
        System.out.printf("\nНАУЧНЫЙ ОТЧЁТ КАФЕДРЫ %s: проектов %d, участий %d%n",
                report.departmentCode(), report.projectCount(), report.participationCount());
        for (ResearchProjectSummary row : report.rows()) {
            System.out.printf("- %s | %s | руководитель %d | участников %d%n",
                    row.projectCode(), row.title(), row.leaderTeacherId(), row.participantCount());
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) throw new IllegalStateException("Ввод завершён");
        return input.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readText(prompt).trim()); }
            catch (NumberFormatException e) { System.out.println("Введите целое число"); }
        }
    }

    private long readLong(String prompt) {
        while (true) {
            try { return Long.parseLong(readText(prompt).trim()); }
            catch (NumberFormatException e) { System.out.println("Введите целое число"); }
        }
    }
}
