package ua.artsschool.service;

import ua.artsschool.exception.ArtsSchoolException;
import ua.artsschool.model.Student;
import ua.artsschool.repository.StudentRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Сервіс управління учнями
 */
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student registerStudent(String firstName, String lastName,
                                   LocalDate birthDate, String phone, String email) {
        if (firstName == null || firstName.isBlank()) throw new ArtsSchoolException("Ім'я учня є обов'язковим");
        if (lastName == null || lastName.isBlank()) throw new ArtsSchoolException("Прізвище учня є обов'язковим");

        Student student = new Student(firstName, lastName, birthDate, phone, email);
        studentRepository.save(student);
        System.out.printf("✅ Учня '%s' зареєстровано (ID: %s)%n", student.getFullName(), student.getId());
        return student;
    }

    public Student getStudent(String id) { return studentRepository.getById(id); }

    public List<Student> getAllStudents() { return studentRepository.findAll(); }

    public List<Student> searchStudents(String query) { return studentRepository.findByName(query); }

    public List<Student> getActiveStudents() { return studentRepository.findActive(); }

    public Student updateStudent(String id, String phone, String email,
                                 String parentName, String parentPhone) {
        Student student = studentRepository.getById(id);
        if (phone != null) student.setPhone(phone);
        if (email != null) student.setEmail(email);
        if (parentName != null) student.setParentName(parentName);
        if (parentPhone != null) student.setParentPhone(parentPhone);
        return studentRepository.save(student);
    }

    public void deactivateStudent(String id) {
        Student student = studentRepository.getById(id);
        student.setStatus(Student.StudentStatus.INACTIVE);
        studentRepository.save(student);
        System.out.printf("ℹ️ Учня '%s' деактивовано%n", student.getFullName());
    }

    public void printStudentList() {
        List<Student> students = studentRepository.findAll();
        System.out.println("\n═══════════════ СПИСОК УЧНІВ ═══════════════");
        if (students.isEmpty()) {
            System.out.println("  Учнів немає");
        } else {
            System.out.printf("  %-5s %-30s %-15s %-10s%n", "№", "ПІБ", "Телефон", "Статус");
            System.out.println("  " + "─".repeat(65));
            int i = 1;
            for (Student s : students) {
                System.out.printf("  %-5d %-30s %-15s %-10s%n",
                        i++, s.getFullName(),
                        s.getPhone() != null ? s.getPhone() : "—",
                        s.getStatus().getDisplayName());
            }
        }
        System.out.println("  Всього: " + students.size());
        System.out.println("═══════════════════════════════════════════");
    }
}
