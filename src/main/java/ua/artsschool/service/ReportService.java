package ua.artsschool.service;

import ua.artsschool.model.ArtDiscipline;
import ua.artsschool.model.Group;
import ua.artsschool.model.Teacher;
import ua.artsschool.repository.GroupRepository;
import ua.artsschool.repository.StudentRepository;
import ua.artsschool.repository.TeacherRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервіс звітності школи мистецтв
 */
public class ReportService {

    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    public ReportService(GroupRepository groupRepository,
                         StudentRepository studentRepository,
                         TeacherRepository teacherRepository) {
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
    }

    /** Загальний дашборд системи */
    public void printDashboard() {
        List<Group> groups = groupRepository.findAll();
        int totalStudents = studentRepository.count();
        int totalTeachers = teacherRepository.count();
        int totalGroups = groups.size();

        long activeGroups = groups.stream()
                .filter(g -> g.getStatus() == Group.GroupStatus.ACTIVE).count();
        long fullGroups = groups.stream().filter(Group::isFull).count();
        long underfilledGroups = groups.stream().filter(Group::isUnderfilled).count();

        double avgFill = groups.stream()
                .mapToDouble(Group::getFillRate)
                .average().orElse(0);

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║          🎨 ШКОЛА МИСТЕЦТВ — ДАШБОРД               ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf("║  👨‍🎓 Учнів:          %-32d║%n", totalStudents);
        System.out.printf("║  👨‍🏫 Викладачів:     %-32d║%n", totalTeachers);
        System.out.printf("║  📚 Груп всього:    %-32d║%n", totalGroups);
        System.out.printf("║  ✅ Активних груп:  %-32d║%n", activeGroups);
        System.out.printf("║  🔴 Переповнених:   %-32d║%n", fullGroups);
        System.out.printf("║  🟡 Недокомплект:   %-32d║%n", underfilledGroups);
        System.out.printf("║  📊 Серед. заповн:  %-31.1f%%%n", avgFill);
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    /** Звіт наповненості по всіх групах */
    public void printCapacityReport() {
        List<Group> groups = groupRepository.findAll();
        System.out.println("\n═══════════════ ЗВІТ НАПОВНЕНОСТІ ГРУП ═══════════════");
        System.out.printf("%-22s %-16s %-20s %s%n", "Група", "Дисципліна", "Наповненість", "Статус");
        System.out.println("─".repeat(75));

        groups.stream()
                .sorted(Comparator.comparingDouble(Group::getFillRate).reversed())
                .forEach(g -> {
                    String bar = buildProgressBar(g.getFillRate(), 10);
                    System.out.printf("%-22s %-16s %s %-8s %s%n",
                            g.getName(),
                            g.getDiscipline().getDisplayName(),
                            bar,
                            String.format("%d/%d", g.getCurrentSize(), g.getMaxCapacity()),
                            g.getStatus().getDisplayName());
                });

        System.out.println("─".repeat(75));
        System.out.printf("Всього груп: %d | Учнів у системі: %d%n",
                groups.size(),
                groups.stream().mapToInt(Group::getCurrentSize).sum());
    }

    /** Звіт по дисциплінах */
    public void printDisciplineReport() {
        System.out.println("\n═══════════════ ЗВІТ ПО ДИСЦИПЛІНАХ ═════════════════");
        System.out.printf("%-22s  %-6s  %-8s  %-8s%n", "Дисципліна", "Груп", "Учнів", "Заповн.");
        System.out.println("─".repeat(55));

        Map<ArtDiscipline, List<Group>> byDiscipline = groupRepository.findAll()
                .stream().collect(Collectors.groupingBy(Group::getDiscipline));

        byDiscipline.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ArtDiscipline::getDisplayName)))
                .forEach(entry -> {
                    int groupCount = entry.getValue().size();
                    int studentCount = entry.getValue().stream().mapToInt(Group::getCurrentSize).sum();
                    double avgFill = entry.getValue().stream()
                            .mapToDouble(Group::getFillRate).average().orElse(0);
                    System.out.printf("%-22s  %-6d  %-8d  %.0f%%%n",
                            entry.getKey().getDisplayName(), groupCount, studentCount, avgFill);
                });
        System.out.println("─".repeat(55));
    }

    /** Навантаження викладачів */
    public void printTeacherLoadReport() {
        System.out.println("\n═══════════════ НАВАНТАЖЕННЯ ВИКЛАДАЧІВ ══════════════");
        for (Teacher teacher : teacherRepository.findActive()) {
            List<Group> groups = groupRepository.findByTeacherId(teacher.getId());
            int totalStudents = groups.stream().mapToInt(Group::getCurrentSize).sum();
            System.out.printf("%-25s | Груп: %2d | Учнів: %3d%n",
                    teacher.getFullName(), groups.size(), totalStudents);
            groups.forEach(g ->
                    System.out.printf("   └─ %-20s %s%n", g.getName(), g.getCapacityDescription()));
        }
        System.out.println("─".repeat(55));
    }

    private String buildProgressBar(double percent, int width) {
        int filled = (int) Math.round(percent / 100.0 * width);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < width; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        return bar.toString();
    }
}
