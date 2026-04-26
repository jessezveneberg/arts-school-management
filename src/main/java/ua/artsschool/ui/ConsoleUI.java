package ua.artsschool.ui;

import ua.artsschool.AppContext;
import ua.artsschool.exception.ArtsSchoolException;
import ua.artsschool.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Консольний інтерфейс користувача
 */
public class ConsoleUI {

    private final AppContext ctx;
    private final Scanner scanner;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public ConsoleUI(AppContext ctx) {
        this.ctx = ctx;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printWelcome();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            try {
                running = handleMainMenu(choice);
            } catch (ArtsSchoolException e) {
                System.out.println("❌ Помилка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("❌ Системна помилка: " + e.getMessage());
            }
        }
        System.out.println("\n👋 До побачення!");
    }

    private void printWelcome() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║    🎨 ШКОЛА МИСТЕЦТВ — СИСТЕМА УПРАВЛІННЯ          ║");
        System.out.println("║         Автоматичний контроль наповненості           ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    private void printMainMenu() {
        int pending = ctx.capacityMonitorService.getPendingCount();
        String alertBadge = pending > 0 ? " [" + pending + " сповіщень]" : "";
        System.out.println("\n┌─────────── ГОЛОВНЕ МЕНЮ" + alertBadge + " ───────────────┐");
        System.out.println("│  1. Учні                                            │");
        System.out.println("│  2. Викладачі                                       │");
        System.out.println("│  3. Групи                                           │");
        System.out.println("│  4. Зарахування / Відрахування                     │");
        System.out.println("│  5. Звіти і статистика                              │");
        System.out.println("│  6. Перевірка наповненості                          │");
        System.out.println("│  0. Вихід                                           │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        System.out.print("Ваш вибір: ");
    }

    private boolean handleMainMenu(String choice) {
        return switch (choice) {
            case "1" -> { studentsMenu(); yield true; }
            case "2" -> { teachersMenu(); yield true; }
            case "3" -> { groupsMenu(); yield true; }
            case "4" -> { enrollmentMenu(); yield true; }
            case "5" -> { reportsMenu(); yield true; }
            case "6" -> { ctx.groupService.runCapacityCheck(); yield true; }
            case "0" -> false;
            default -> { System.out.println("⚠️ Невідомий вибір"); yield true; }
        };
    }

    // ─── УЧНІ ────────────────────────────────────────────────────────────────

    private void studentsMenu() {
        System.out.println("\n── УЧНІ ──");
        System.out.println("1. Список учнів");
        System.out.println("2. Додати учня");
        System.out.println("3. Пошук учня");
        System.out.print("Вибір: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> ctx.studentService.printStudentList();
            case "2" -> addStudent();
            case "3" -> searchStudent();
        }
    }

    private void addStudent() {
        System.out.print("Прізвище: ");
        String last = scanner.nextLine().trim();
        System.out.print("Ім'я: ");
        String first = scanner.nextLine().trim();
        System.out.print("Дата народження (дд.мм.рррр): ");
        LocalDate bd = null;
        try { bd = LocalDate.parse(scanner.nextLine().trim(), DATE_FMT); }
        catch (Exception ignored) { System.out.println("⚠️ Дату пропущено"); }
        System.out.print("Телефон: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        ctx.studentService.registerStudent(first, last, bd, phone, email.isEmpty() ? null : email);
    }

    private void searchStudent() {
        System.out.print("Введіть ПІБ для пошуку: ");
        String q = scanner.nextLine().trim();
        List<Student> found = ctx.studentService.searchStudents(q);
        if (found.isEmpty()) {
            System.out.println("Нічого не знайдено");
        } else {
            found.forEach(s -> System.out.printf("  [%s] %s — %s%n",
                    s.getId().substring(0, 8), s.getFullName(), s.getStatus().getDisplayName()));
        }
    }

    // ─── ВИКЛАДАЧІ ───────────────────────────────────────────────────────────

    private void teachersMenu() {
        System.out.println("\n── ВИКЛАДАЧІ ──");
        System.out.println("1. Список викладачів");
        System.out.println("2. Додати викладача");
        System.out.print("Вибір: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> ctx.teacherService.printTeacherList();
            case "2" -> addTeacher();
        }
    }

    private void addTeacher() {
        System.out.print("Прізвище: ");
        String last = scanner.nextLine().trim();
        System.out.print("Ім'я: ");
        String first = scanner.nextLine().trim();
        System.out.print("Телефон: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.println("Доступні дисципліни:");
        ArtDiscipline[] all = ArtDiscipline.values();
        for (int i = 0; i < all.length; i++) {
            System.out.printf("  %2d. %s%n", i + 1, all[i].getDisplayName());
        }
        System.out.print("Введіть номери через кому (наприклад 1,3): ");
        String[] parts = scanner.nextLine().trim().split(",");
        List<ArtDiscipline> disciplines = Arrays.stream(parts)
                .map(String::trim)
                .map(p -> {
                    try { return all[Integer.parseInt(p) - 1]; } catch (Exception e) { return null; }
                })
                .filter(d -> d != null)
                .toList();
        ctx.teacherService.registerTeacher(first, last, phone,
                email.isEmpty() ? null : email, disciplines);
    }

    // ─── ГРУПИ ───────────────────────────────────────────────────────────────

    private void groupsMenu() {
        System.out.println("\n── ГРУПИ ──");
        System.out.println("1. Всі групи");
        System.out.println("2. Доступні для запису");
        System.out.println("3. Недоукомплектовані");
        System.out.println("4. Деталі групи");
        System.out.println("5. Створити групу");
        System.out.print("Вибір: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> printGroupList(ctx.groupService.getAllGroups());
            case "2" -> printGroupList(ctx.groupService.getAvailableGroups());
            case "3" -> printGroupList(ctx.groupService.getUnderfilledGroups());
            case "4" -> { System.out.print("ID групи (перші 8 символів): ");
                findAndShowGroup(scanner.nextLine().trim()); }
            case "5" -> createGroup();
        }
    }

    private void printGroupList(List<Group> groups) {
        if (groups.isEmpty()) { System.out.println("  Групи не знайдено"); return; }
        System.out.printf("\n  %-8s %-22s %-16s %s%n", "ID", "Назва", "Дисципліна", "Наповненість");
        System.out.println("  " + "─".repeat(70));
        groups.forEach(g -> System.out.printf("  %-8s %-22s %-16s %s%n",
                g.getId().substring(0, 8), g.getName(),
                g.getDiscipline().getDisplayName(), g.getCapacityDescription()));
    }

    private void findAndShowGroup(String idPrefix) {
        ctx.groupService.getAllGroups().stream()
                .filter(g -> g.getId().startsWith(idPrefix))
                .findFirst()
                .ifPresentOrElse(
                        g -> ctx.groupService.printGroupDetails(g.getId()),
                        () -> System.out.println("Групу не знайдено"));
    }

    private void createGroup() {
        System.out.print("Назва групи: ");
        String name = scanner.nextLine().trim();
        System.out.println("Дисципліна:");
        ArtDiscipline[] all = ArtDiscipline.values();
        for (int i = 0; i < all.length; i++)
            System.out.printf("  %2d. %s%n", i + 1, all[i].getDisplayName());
        System.out.print("Номер: ");
        ArtDiscipline disc = null;
        try { disc = all[Integer.parseInt(scanner.nextLine().trim()) - 1]; }
        catch (Exception e) { System.out.println("Невірний вибір"); return; }

        System.out.print("Min учнів: ");
        int min;
        System.out.print("Max учнів: ");
        int max;
        try {
            min = Integer.parseInt(scanner.nextLine().trim());
            max = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) { System.out.println("Невірне число"); return; }

        System.out.print("Розклад (наприклад Пн,Ср 15:00): ");
        String schedule = scanner.nextLine().trim();
        System.out.print("Вікова категорія: ");
        String age = scanner.nextLine().trim();
        System.out.print("Кімната/Зал: ");
        String room = scanner.nextLine().trim();

        // Вибір викладача
        List<Teacher> teachers = ctx.teacherService.getTeachersByDiscipline(disc);
        String teacherId = null;
        if (!teachers.isEmpty()) {
            System.out.println("Доступні викладачі:");
            for (int i = 0; i < teachers.size(); i++)
                System.out.printf("  %d. %s%n", i + 1, teachers.get(i).getFullName());
            System.out.print("Вибір (або Enter для пропуску): ");
            String tc = scanner.nextLine().trim();
            try { teacherId = teachers.get(Integer.parseInt(tc) - 1).getId(); }
            catch (Exception ignored) {}
        }

        ctx.groupService.createGroup(name, disc, teacherId, min, max, schedule, age, room);
    }

    // ─── ЗАРАХУВАННЯ ─────────────────────────────────────────────────────────

    private void enrollmentMenu() {
        System.out.println("\n── ЗАРАХУВАННЯ / ВІДРАХУВАННЯ ──");
        System.out.println("1. Зарахувати учня до групи");
        System.out.println("2. Відрахувати учня з групи");
        System.out.println("3. Перевести учня між групами");
        System.out.print("Вибір: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> enrollStudentUI();
            case "2" -> withdrawStudentUI();
            case "3" -> transferStudentUI();
        }
    }

    private void enrollStudentUI() {
        System.out.print("Пошук учня (ПІБ): ");
        List<Student> students = ctx.studentService.searchStudents(scanner.nextLine().trim());
        if (students.isEmpty()) { System.out.println("Учня не знайдено"); return; }
        for (int i = 0; i < students.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, students.get(i).getFullName());
        System.out.print("Вибір: ");
        Student student;
        try { student = students.get(Integer.parseInt(scanner.nextLine().trim()) - 1); }
        catch (Exception e) { System.out.println("Невірний вибір"); return; }

        List<Group> groups = ctx.groupService.getAvailableGroups();
        if (groups.isEmpty()) { System.out.println("Немає доступних груп"); return; }
        printGroupList(groups);
        System.out.print("ID групи (перші 8 символів): ");
        String gPrefix = scanner.nextLine().trim();
        groups.stream()
                .filter(g -> g.getId().startsWith(gPrefix))
                .findFirst()
                .ifPresentOrElse(
                        g -> ctx.groupService.enrollStudent(student.getId(), g.getId()),
                        () -> System.out.println("Групу не знайдено"));
    }

    private void withdrawStudentUI() {
        System.out.print("Пошук учня (ПІБ): ");
        List<Student> students = ctx.studentService.searchStudents(scanner.nextLine().trim());
        if (students.isEmpty()) { System.out.println("Учня не знайдено"); return; }
        for (int i = 0; i < students.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, students.get(i).getFullName());
        System.out.print("Вибір: ");
        Student student;
        try { student = students.get(Integer.parseInt(scanner.nextLine().trim()) - 1); }
        catch (Exception e) { System.out.println("Невірний вибір"); return; }

        List<Group> allGroups = ctx.groupService.getAllGroups();
        List<Group> studentGroups = allGroups.stream()
                .filter(g -> g.getStudentIds().contains(student.getId()))
                .toList();

        if (studentGroups.isEmpty()) { System.out.println("Учень не навчається в жодній групі"); return; }
        for (int i = 0; i < studentGroups.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, studentGroups.get(i).getName());
        System.out.print("Вибір групи: ");
        Group group;
        try { group = studentGroups.get(Integer.parseInt(scanner.nextLine().trim()) - 1); }
        catch (Exception e) { System.out.println("Невірний вибір"); return; }

        ctx.groupService.withdrawStudent(student.getId(), group.getId());
    }

    private void transferStudentUI() {
        System.out.print("Пошук учня (ПІБ): ");
        List<Student> students = ctx.studentService.searchStudents(scanner.nextLine().trim());
        if (students.isEmpty()) { System.out.println("Учня не знайдено"); return; }
        for (int i = 0; i < students.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, students.get(i).getFullName());
        System.out.print("Вибір: ");
        Student student;
        try { student = students.get(Integer.parseInt(scanner.nextLine().trim()) - 1); }
        catch (Exception e) { System.out.println("Невірний вибір"); return; }

        List<Group> fromGroups = ctx.groupService.getAllGroups().stream()
                .filter(g -> g.getStudentIds().contains(student.getId())).toList();
        if (fromGroups.isEmpty()) { System.out.println("Учень не навчається в жодній групі"); return; }
        System.out.println("Поточні групи:");
        for (int i = 0; i < fromGroups.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, fromGroups.get(i).getName());
        System.out.print("З якої групи (вибір): ");
        Group fromGroup;
        try { fromGroup = fromGroups.get(Integer.parseInt(scanner.nextLine().trim()) - 1); }
        catch (Exception e) { System.out.println("Невірний вибір"); return; }

        List<Group> toGroups = ctx.groupService.getAvailableGroups().stream()
                .filter(g -> !g.getId().equals(fromGroup.getId())).toList();
        printGroupList(toGroups);
        System.out.print("ID групи призначення (перші 8 символів): ");
        String gPrefix = scanner.nextLine().trim();
        toGroups.stream()
                .filter(g -> g.getId().startsWith(gPrefix))
                .findFirst()
                .ifPresentOrElse(
                        g -> ctx.groupService.transferStudent(student.getId(), fromGroup.getId(), g.getId()),
                        () -> System.out.println("Групу не знайдено"));
    }

    // ─── ЗВІТИ ───────────────────────────────────────────────────────────────

    private void reportsMenu() {
        System.out.println("\n── ЗВІТИ ──");
        System.out.println("1. Дашборд");
        System.out.println("2. Наповненість груп");
        System.out.println("3. По дисциплінах");
        System.out.println("4. Навантаження викладачів");
        System.out.print("Вибір: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> ctx.reportService.printDashboard();
            case "2" -> ctx.reportService.printCapacityReport();
            case "3" -> ctx.reportService.printDisciplineReport();
            case "4" -> ctx.reportService.printTeacherLoadReport();
        }
    }
}
