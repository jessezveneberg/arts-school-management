package ua.artsschool.service;

import ua.artsschool.model.CapacityAlert;
import ua.artsschool.model.Group;
import ua.artsschool.repository.GroupRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервіс автоматичного контролю наповненості груп.
 * Генерує сповіщення при зміні статусу та критичних станах.
 */
public class CapacityMonitorService {

    private final GroupRepository groupRepository;
    private final List<CapacityAlert> alertHistory = new ArrayList<>();

    // Поріг "майже заповнена" у відсотках
    private static final double APPROACHING_FULL_THRESHOLD = 80.0;

    public CapacityMonitorService(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    /**
     * Перевірити групу після зміни складу та згенерувати відповідне сповіщення
     */
    public CapacityAlert checkAndAlert(Group group) {
        CapacityAlert alert = buildAlert(group);
        if (alert != null) {
            alertHistory.add(alert);
            printAlert(alert);
        }
        return alert;
    }

    /**
     * Повна перевірка всіх груп системи
     */
    public List<CapacityAlert> runFullCheck() {
        List<CapacityAlert> newAlerts = new ArrayList<>();
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║      АВТОМАТИЧНА ПЕРЕВІРКА НАПОВНЕНОСТІ ГРУП        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        for (Group group : groupRepository.findAll()) {
            CapacityAlert alert = buildAlert(group);
            if (alert != null) {
                newAlerts.add(alert);
                alertHistory.add(alert);
                printAlert(alert);
            }
        }

        if (newAlerts.isEmpty()) {
            System.out.println("  ✅ Усі групи в нормі");
        }

        // Статистика
        printSummary();
        return newAlerts;
    }

    /**
     * Побудова сповіщення залежно від стану групи
     */
    private CapacityAlert buildAlert(Group group) {
        CapacityAlert.AlertType type = null;
        String message = null;

        if (group.isOverfilled()) {
            type = CapacityAlert.AlertType.GROUP_FULL;
            message = String.format("Кількість учнів (%d) перевищує максимум (%d)!",
                    group.getCurrentSize(), group.getMaxCapacity());
        } else if (group.isFull()) {
            type = CapacityAlert.AlertType.GROUP_FULL;
            message = String.format("Група заповнена до максимуму (%d/%d). Нові записи неможливі.",
                    group.getCurrentSize(), group.getMaxCapacity());
        } else if (group.isUnderfilled() && group.getCurrentSize() > 0) {
            type = CapacityAlert.AlertType.GROUP_UNDERFILLED;
            message = String.format("Недостатньо учнів: %d з мінімально необхідних %d. Потрібно ще %d.",
                    group.getCurrentSize(), group.getMinCapacity(),
                    group.getMinCapacity() - group.getCurrentSize());
        } else if (group.getCurrentSize() == 0) {
            type = CapacityAlert.AlertType.GROUP_FORMING;
            message = "Групу створено. Розпочато набір учнів. Вільних місць: " + group.getMaxCapacity();
        } else if (group.getFillRate() >= APPROACHING_FULL_THRESHOLD) {
            type = CapacityAlert.AlertType.APPROACHING_FULL;
            message = String.format("Заповнено %.0f%% (вільних місць: %d).",
                    group.getFillRate(), group.getAvailableSlots());
        }

        if (type == null) return null;
        return new CapacityAlert(group.getId(), group.getName(), type, message);
    }

    private void printAlert(CapacityAlert alert) {
        System.out.printf("  %s | Група: %-20s | %s%n",
                alert.getAlertType().getDisplayName(),
                alert.getGroupName(),
                alert.getMessage());
    }

    /**
     * Вивести зведену статистику наповненості
     */
    public void printSummary() {
        List<Group> groups = groupRepository.findAll();
        if (groups.isEmpty()) return;

        long full = groups.stream().filter(Group::isFull).count();
        long underfilled = groups.stream().filter(Group::isUnderfilled).count();
        long forming = groups.stream().filter(g -> g.getCurrentSize() == 0).count();
        long normal = groups.stream()
                .filter(g -> !g.isFull() && !g.isUnderfilled() && g.getCurrentSize() > 0)
                .count();

        System.out.println("\n─────────────── ЗВЕДЕННЯ ───────────────");
        System.out.printf("  Всього груп:          %d%n", groups.size());
        System.out.printf("  🔴 Заповнені:          %d%n", full);
        System.out.printf("  🟡 Недоукомплектовані: %d%n", underfilled);
        System.out.printf("  🔵 На наборі:          %d%n", forming);
        System.out.printf("  ✅ В нормі:            %d%n", normal);
        System.out.println("────────────────────────────────────────");
    }

    /**
     * Отримати непідтверджені сповіщення
     */
    public List<CapacityAlert> getPendingAlerts() {
        return alertHistory.stream()
                .filter(a -> !a.isAcknowledged())
                .collect(Collectors.toList());
    }

    /**
     * Підтвердити всі сповіщення
     */
    public void acknowledgeAll() {
        alertHistory.forEach(a -> a.setAcknowledged(true));
    }

    public List<CapacityAlert> getAlertHistory() { return new ArrayList<>(alertHistory); }

    public int getPendingCount() { return (int) alertHistory.stream().filter(a -> !a.isAcknowledged()).count(); }
}
