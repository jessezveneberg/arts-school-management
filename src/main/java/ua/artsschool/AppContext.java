package ua.artsschool;

import ua.artsschool.repository.*;
import ua.artsschool.service.*;

/**
 * Контейнер залежностей — ініціалізує і зберігає всі сервіси
 */
public class AppContext {

    // Репозиторії
    public final StudentRepository studentRepository;
    public final TeacherRepository teacherRepository;
    public final GroupRepository groupRepository;
    public final EnrollmentRepository enrollmentRepository;

    // Сервіси
    public final StudentService studentService;
    public final TeacherService teacherService;
    public final CapacityMonitorService capacityMonitorService;
    public final GroupService groupService;
    public final ReportService reportService;

    public AppContext() {
        // Ініціалізація репозиторіїв
        studentRepository = new StudentRepository();
        teacherRepository = new TeacherRepository();
        groupRepository = new GroupRepository();
        enrollmentRepository = new EnrollmentRepository();

        // Ініціалізація сервісів
        studentService = new StudentService(studentRepository);
        teacherService = new TeacherService(teacherRepository);
        capacityMonitorService = new CapacityMonitorService(groupRepository);
        groupService = new GroupService(
                groupRepository, studentRepository,
                teacherRepository, enrollmentRepository,
                capacityMonitorService);
        reportService = new ReportService(groupRepository, studentRepository, teacherRepository);
    }
}
