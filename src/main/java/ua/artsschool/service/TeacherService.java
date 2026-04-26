package ua.artsschool.service;

import ua.artsschool.exception.ArtsSchoolException;
import ua.artsschool.model.ArtDiscipline;
import ua.artsschool.model.Teacher;
import ua.artsschool.repository.TeacherRepository;

import java.util.List;

/**
 * Сервіс управління викладачами
 */
public class TeacherService {

    private final TeacherRepository teacherRepository;

    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public Teacher registerTeacher(String firstName, String lastName,
                                   String phone, String email,
                                   List<ArtDiscipline> disciplines) {
        if (firstName == null || firstName.isBlank()) throw new ArtsSchoolException("Ім'я викладача є обов'язковим");
        if (lastName == null || lastName.isBlank()) throw new ArtsSchoolException("Прізвище є обов'язковим");

        Teacher teacher = new Teacher(firstName, lastName, phone, email);
        if (disciplines != null) {
            disciplines.forEach(teacher::addDiscipline);
        }
        teacherRepository.save(teacher);
        System.out.printf("✅ Викладача '%s' зареєстровано (ID: %s)%n", teacher.getFullName(), teacher.getId());
        return teacher;
    }

    public Teacher getTeacher(String id) { return teacherRepository.getById(id); }

    public List<Teacher> getAllTeachers() { return teacherRepository.findAll(); }

    public List<Teacher> getActiveTeachers() { return teacherRepository.findActive(); }

    public List<Teacher> getTeachersByDiscipline(ArtDiscipline discipline) {
        return teacherRepository.findByDiscipline(discipline);
    }

    public void deactivateTeacher(String id) {
        Teacher teacher = teacherRepository.getById(id);
        teacher.setActive(false);
        teacherRepository.save(teacher);
        System.out.printf("ℹ️ Викладача '%s' деактивовано%n", teacher.getFullName());
    }

    public void printTeacherList() {
        List<Teacher> teachers = teacherRepository.findAll();
        System.out.println("\n═══════════════ ВИКЛАДАЧІ ════════════════");
        if (teachers.isEmpty()) {
            System.out.println("  Викладачів немає");
        } else {
            for (int i = 0; i < teachers.size(); i++) {
                Teacher t = teachers.get(i);
                System.out.printf("  %d. %-25s %s%n", i + 1, t.getFullName(),
                        t.isActive() ? "✅" : "❌");
                System.out.printf("     Дисципліни: %s%n", t.getDisciplines());
            }
        }
        System.out.println("════════════════════════════════════════");
    }
}
