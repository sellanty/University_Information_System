package ru.vsu.university.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ru.vsu.university.domain.AssignmentStatus;
import ru.vsu.university.domain.Course;
import ru.vsu.university.domain.DepartmentReport;
import ru.vsu.university.domain.Teacher;
import ru.vsu.university.domain.TeacherWorkload;
import ru.vsu.university.domain.TeachingAssignment;
import ru.vsu.university.domain.ParticipationRole;
import ru.vsu.university.domain.ProjectParticipation;
import ru.vsu.university.domain.ResearchDepartmentReport;
import ru.vsu.university.domain.ResearchProject;
import ru.vsu.university.domain.ResearchProjectSummary;
import ru.vsu.university.repository.AssignmentRepository;
import ru.vsu.university.repository.CourseRepository;
import ru.vsu.university.repository.TeacherRepository;
import ru.vsu.university.repository.ParticipationRepository;
import ru.vsu.university.repository.ResearchProjectRepository;

public final class UniversityService {
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final ResearchProjectRepository projectRepository;
    private final ParticipationRepository participationRepository;

    public UniversityService(TeacherRepository teacherRepository, CourseRepository courseRepository,
                             AssignmentRepository assignmentRepository, ResearchProjectRepository projectRepository,
                             ParticipationRepository participationRepository) {
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
        this.projectRepository = projectRepository;
        this.participationRepository = participationRepository;
    }

    public Teacher addTeacher(String fullName, String position, String departmentCode) {
        return teacherRepository.create(fullName, position, departmentCode);
    }

    public Teacher updateTeacher(long teacherId, String fullName, String position) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден: " + teacherId));
        teacher.updateProfile(fullName, position);
        return teacher;
    }

    public List<Teacher> listTeachers() { return teacherRepository.findAll(); }

    public Course addCourse(String code, String title, String departmentCode) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Код дисциплины не задан");
        if (courseRepository.findAll().stream().anyMatch(c -> c.getCode().equalsIgnoreCase(code.trim()))) {
            throw new IllegalArgumentException("Код дисциплины уже существует: " + code);
        }
        return courseRepository.create(code, title, departmentCode);
    }

    public List<Course> listCourses() { return courseRepository.findAll(); }

    public TeachingAssignment assignTeacher(long teacherId, long courseId, int hours) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден: " + teacherId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Дисциплина не найдена: " + courseId));
        if (hours <= 0) throw new IllegalArgumentException("Часы должны быть положительными");
        if (!teacher.getDepartmentCode().equals(course.getDepartmentCode())) {
            throw new IllegalArgumentException("Преподаватель и дисциплина относятся к разным кафедрам");
        }
        boolean duplicate = assignmentRepository.findAll().stream().anyMatch(a ->
                a.getTeacherId() == teacherId && a.getCourseId() == courseId
                        && a.getStatus() != AssignmentStatus.CANCELED);
        if (duplicate) throw new IllegalArgumentException("Нагрузка по этой дисциплине уже назначена");
        return assignmentRepository.create(teacherId, courseId, hours);
    }

    public TeachingAssignment approveAssignment(long assignmentId) {
        TeachingAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Назначение не найдено: " + assignmentId));
        assignment.approve();
        return assignment;
    }

    public TeachingAssignment completeAssignment(long assignmentId) {
        TeachingAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Назначение не найдено: " + assignmentId));
        assignment.complete();
        return assignment;
    }

    public TeachingAssignment cancelAssignment(long assignmentId) {
        TeachingAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Назначение не найдено: " + assignmentId));
        assignment.cancel();
        return assignment;
    }

    public List<TeachingAssignment> listAssignments() { return assignmentRepository.findAll(); }

    public List<TeachingAssignment> getTeacherWorkload(long teacherId) {
        if (teacherRepository.findById(teacherId).isEmpty()) {
            throw new IllegalArgumentException("Преподаватель не найден: " + teacherId);
        }
        return assignmentRepository.findByTeacherId(teacherId);
    }

    public DepartmentReport getDepartmentReport(String departmentCode) {
        if (departmentCode == null || departmentCode.isBlank()) {
            throw new IllegalArgumentException("Необходимо указать кафедру");
        }
        String code = departmentCode.trim().toUpperCase(Locale.ROOT);
        List<TeacherWorkload> rows = new ArrayList<>();
        int total = 0;
        for (Teacher teacher : teacherRepository.findAll()) {
            if (!teacher.getDepartmentCode().equals(code)) continue;
            int planned = 0, approved = 0, completed = 0;
            for (TeachingAssignment a : assignmentRepository.findByTeacherId(teacher.getId())) {
                switch (a.getStatus()) {
                    case PLANNED -> planned += a.getHours();
                    case APPROVED -> approved += a.getHours();
                    case COMPLETED -> completed += a.getHours();
                    case CANCELED -> { /* отмененная нагрузка в отчет не входит */ }
                }
            }
            int teacherTotal = planned + approved + completed;
            rows.add(new TeacherWorkload(teacher.getId(), teacher.getFullName(),
                    planned, approved, completed, teacherTotal));
            total += teacherTotal;
        }
        return new DepartmentReport(code, rows, total);
    }

    // UC12: научный руководитель — существующий преподаватель; кафедра проекта совпадает с его кафедрой.
    public ResearchProject addResearchProject(String code, String title, long leaderTeacherId) {
        Teacher leader = teacherRepository.findById(leaderTeacherId)
                .orElseThrow(() -> new IllegalArgumentException("Научный руководитель не найден: " + leaderTeacherId));
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Код научного проекта не задан");
        if (projectRepository.findAll().stream().anyMatch(p -> p.getCode().equalsIgnoreCase(code.trim()))) {
            throw new IllegalArgumentException("Код научного проекта уже используется: " + code);
        }
        ResearchProject project = projectRepository.create(code, title, leader.getDepartmentCode(), leader.getId());
        participationRepository.create(project.getId(), leader.getId(), ParticipationRole.LEADER);
        return project;
    }

    // UC13: добавление нового участника к проекту без дублирования руководителя.
    public ProjectParticipation addProjectParticipant(long projectId, long teacherId) {
        ResearchProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Научный проект не найден: " + projectId));
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден: " + teacherId));
        if (!project.getDepartmentCode().equals(teacher.getDepartmentCode())) {
            throw new IllegalArgumentException("Участник и научный проект должны относиться к одной кафедре");
        }
        if (participationRepository.findByProjectId(projectId).stream()
                .anyMatch(p -> p.getTeacherId() == teacherId)) {
            throw new IllegalArgumentException("Преподаватель уже участвует в этом проекте");
        }
        return participationRepository.create(projectId, teacherId, ParticipationRole.MEMBER);
    }

    // UC14: открытый для сотрудников список научных проектов.
    public List<ResearchProject> listResearchProjects() { return projectRepository.findAll(); }

    public List<ProjectParticipation> getProjectParticipants(long projectId) {
        if (projectRepository.findById(projectId).isEmpty()) {
            throw new IllegalArgumentException("Научный проект не найден: " + projectId);
        }
        return participationRepository.findByProjectId(projectId);
    }

    // UC15: участие конкретного преподавателя в научных проектах.
    public List<ResearchProject> getTeacherResearchProjects(long teacherId) {
        if (teacherRepository.findById(teacherId).isEmpty()) {
            throw new IllegalArgumentException("Преподаватель не найден: " + teacherId);
        }
        List<ResearchProject> result = new ArrayList<>();
        for (ProjectParticipation participation : participationRepository.findByTeacherId(teacherId)) {
            result.add(projectRepository.findById(participation.getProjectId()).orElseThrow());
        }
        return result;
    }

    // UC16: агрегированный отчёт по научной деятельности кафедры.
    public ResearchDepartmentReport getResearchDepartmentReport(String departmentCode) {
        if (departmentCode == null || departmentCode.isBlank()) {
            throw new IllegalArgumentException("Необходимо указать кафедру");
        }
        String code = departmentCode.trim().toUpperCase(Locale.ROOT);
        List<ResearchProjectSummary> rows = new ArrayList<>();
        int participationCount = 0;
        for (ResearchProject project : projectRepository.findAll()) {
            if (!project.getDepartmentCode().equals(code)) continue;
            int size = participationRepository.findByProjectId(project.getId()).size();
            rows.add(new ResearchProjectSummary(project.getId(), project.getCode(), project.getTitle(),
                    project.getLeaderTeacherId(), size));
            participationCount += size;
        }
        return new ResearchDepartmentReport(code, rows, rows.size(), participationCount);
    }
}
