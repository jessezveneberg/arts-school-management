package ua.artsschool.service;

import ua.artsschool.exception.ArtsSchoolException;
import ua.artsschool.exception.EntityNotFoundException;
import ua.artsschool.exception.GroupFullException;
import ua.artsschool.model.*;
import ua.artsschool.repository.*;

import java.util.List;
import java.util.Optional;

/**
 * Сервіс управління групами з автоматичним контролем наповненості
 */
public class GroupService {

    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CapacityMonitorService capacityMonitor;

    public GroupService(GroupRepository groupRepository,
                        StudentRepository studentRepository,
                        TeacherRepository teacherRepository,
                        EnrollmentRepository enrollmentRepository,
                        CapacityMonitorService capacityMonitor) {
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.capacityMonitor = capacityMonitor;
    }

    // ─── Операції з групами ───────────────────────────────────────────────────

    public Group createGroup(String name, ArtDiscipline discipline, String teacherId,
                             int minCapacity, int maxCapacity,
                             String schedule, String ageRange, String classroom) {
        if (minCapacity < 1) throw new ArtsSchoolException("Мінімальна кількість учнів повинна бути ≥ 1");
        if (maxCapacity < minCapacity) throw new ArtsSchoolException("Максимум повинен бути ≥ мінімуму");
        if (teacherId != null && !teacherRepository.exists(teacherId))
            throw new EntityNotFoundException("Викладач", teacherId);

        Group group = new Group(name, discipline, teacherId, minCapacity, maxCapacity);
        group.setSchedule(schedule);
        group.setAgeRange(ageRange);
        group.setClassroom(classroom);

        groupRepository.save(group);
        capacityMonitor.checkAndAlert(group);

        System.out.printf("✅ Групу '%s' (%s) створено. Місць: %d–%d%n",
                name, discipline.getDisplayName(), minCapacity, maxCapacity);
        return group;
    }

    public Group getGroup(String id) { return groupRepository.getById(id); }

    public List<Group> getAllGroups() { return groupRepository.findAll(); }

    public List<Group> getGroupsByDiscipline(ArtDiscipline discipline) {
        return groupRepository.findByDiscipline(discipline);
    }

    public List<Group> getAvailableGroups() { return groupRepository.findAvailable(); }

    public List<Group> getUnderfilledGroups() { return groupRepository.findUnderfilled(); }

    public Group updateGroup(String id, String name, String schedule, String ageRange, String classroom) {
        Group group = groupRepository.getById(id);
        if (name != null) group.setName(name);
        if (schedule != null) group.setSchedule(schedule);
        if (ageRange != null) group.setAgeRange(ageRange);
        if (classroom != null) group.setClassroom(classroom);
        return groupRepository.save(group);
    }

    public void closeGroup(String id) {
        Group group = groupRepository.getById(id);
        group.setStatus(Group.GroupStatus.CLOSED);
        groupRepository.save(group);
        System.out.printf("ℹ️ Групу '%s' закрито%n", group.getName());
    }

    public void suspendGroup(String id) {
        Group group = groupRepository.getById(id);
        group.setStatus(Group.GroupStatus.SUSPENDED);
        groupRepository.save(group);
        System.out.printf("⏸️ Групу '%s' призупинено%n", group.getName());
    }

    public void resumeGroup(String id) {
        Group group = groupRepository.getById(id);
        group.setStatus(Group.GroupStatus.ACTIVE);
        groupRepository.save(group);
        capacityMonitor.checkAndAlert(group);
        System.out.printf("▶️ Групу '%s' відновлено%n", group.getName());
    }

    // ─── Зарахування / відрахування ──────────────────────────────────────────

    /**
     * Зарахування учня до групи з автоматичним контролем наповненості
     */
    public Enrollment enrollStudent(String studentId, String groupId) {
        Student student = studentRepository.getById(studentId);
        Group group = groupRepository.getById(groupId);

        if (!group.canEnroll()) {
            throw new GroupFullException(group.getName());
        }
        if (enrollmentRepository.isStudentEnrolledInGroup(studentId, groupId)) {
            throw new ArtsSchoolException("Учень '" + student.getFullName() + "' вже навчається у групі '" + group.getName() + "'");
        }

        boolean statusBefore = group.isFull();
        group.addStudent(studentId);
        groupRepository.save(group);

        Enrollment enrollment = new Enrollment(studentId, groupId);
        enrollmentRepository.save(enrollment);

        System.out.printf("✅ %s зараховано до групи '%s'. Наповненість: %s%n",
                student.getFullName(), group.getName(), group.getCapacityDescription());

        // Автоматичний контроль наповненості
        capacityMonitor.checkAndAlert(group);

        return enrollment;
    }

    /**
     * Відрахування учня з групи з автоматичним оновленням статусу
     */
    public void withdrawStudent(String studentId, String groupId) {
        Student student = studentRepository.getById(studentId);
        Group group = groupRepository.getById(groupId);

        Optional<Enrollment> enrollment = enrollmentRepository.findActiveByStudentAndGroup(studentId, groupId);
        if (enrollment.isEmpty()) {
            throw new ArtsSchoolException("Учень '" + student.getFullName() + "' не навчається у цій групі");
        }

        group.removeStudent(studentId);
        groupRepository.save(group);

        Enrollment e = enrollment.get();
        e.setStatus(Enrollment.EnrollmentStatus.WITHDRAWN);
        enrollmentRepository.save(e);

        System.out.printf("ℹ️ %s відраховано з групи '%s'. Наповненість: %s%n",
                student.getFullName(), group.getName(), group.getCapacityDescription());

        // Автоматичний контроль наповненості
        capacityMonitor.checkAndAlert(group);
    }

    /**
     * Переведення учня між групами
     */
    public Enrollment transferStudent(String studentId, String fromGroupId, String toGroupId) {
        withdrawStudent(studentId, fromGroupId);
        Enrollment newEnrollment = enrollStudent(studentId, toGroupId);
        newEnrollment.setStatus(Enrollment.EnrollmentStatus.TRANSFERRED);
        enrollmentRepository.save(newEnrollment);
        Student student = studentRepository.getById(studentId);
        Group toGroup = groupRepository.getById(toGroupId);
        System.out.printf("🔄 %s переведено до групи '%s'%n", student.getFullName(), toGroup.getName());
        return newEnrollment;
    }

    // ─── Звіти ───────────────────────────────────────────────────────────────

    /** Оновити ліміти наповненості групи */
    public Group updateCapacityLimits(String groupId, int newMin, int newMax) {
        if (newMin < 1) throw new ArtsSchoolException("Мінімум ≥ 1");
        if (newMax < newMin) throw new ArtsSchoolException("Максимум ≥ мінімуму");
        Group group = groupRepository.getById(groupId);
        group.setMinCapacity(newMin);
        group.setMaxCapacity(newMax);
        group.autoUpdateStatus();
        groupRepository.save(group);
        capacityMonitor.checkAndAlert(group);
        System.out.printf("📊 Ліміти групи '%s' оновлено: %d–%d%n", group.getName(), newMin, newMax);
        return group;
    }

    public void printGroupDetails(String groupId) {
        Group group = groupRepository.getById(groupId);
        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.printf("│ Група: %-33s│%n", group.getName());
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf("│ Дисципліна:  %-27s│%n", group.getDiscipline().getDisplayName());
        System.out.printf("│ Статус:      %-27s│%n", group.getStatus().getDisplayName());
        System.out.printf("│ Наповненість:%-27s│%n", group.getCapacityDescription());
        System.out.printf("│ Розклад:     %-27s│%n", group.getSchedule() != null ? group.getSchedule() : "—");
        System.out.printf("│ Вік:         %-27s│%n", group.getAgeRange() != null ? group.getAgeRange() : "—");
        System.out.printf("│ Кімната:     %-27s│%n", group.getClassroom() != null ? group.getClassroom() : "—");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.println("│ Учні:                                   │");
        if (group.getStudentIds().isEmpty()) {
            System.out.println("│   (немає учнів)                         │");
        } else {
            for (String sid : group.getStudentIds()) {
                try {
                    String name = studentRepository.getById(sid).getFullName();
                    System.out.printf("│   • %-37s│%n", name);
                } catch (EntityNotFoundException e) {
                    System.out.printf("│   • [ID: %-32s]│%n", sid);
                }
            }
        }
        System.out.println("└─────────────────────────────────────────┘");
    }

    public void runCapacityCheck() {
        capacityMonitor.runFullCheck();
    }
}
