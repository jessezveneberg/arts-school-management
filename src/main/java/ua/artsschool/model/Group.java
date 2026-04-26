package ua.artsschool.model;

import java.util.*;

/**
 * Модель навчальної групи з автоматичним контролем наповненості
 */
public class Group {
    private String id;
    private String name;
    private ArtDiscipline discipline;
    private String teacherId;
    private int minCapacity;
    private int maxCapacity;
    private List<String> studentIds;
    private GroupStatus status;
    private String schedule;       // Розклад занять (наприклад "Пн,Ср 15:00-16:30")
    private String ageRange;       // Вікова категорія (наприклад "7-10 років")
    private String classroom;      // Навчальна кімната/зал

    public enum GroupStatus {
        FORMING("Набір"),
        ACTIVE("Активна"),
        FULL("Переповнена"),
        UNDERFILLED("Недоукомплектована"),
        SUSPENDED("Призупинена"),
        CLOSED("Закрита");

        private final String displayName;
        GroupStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public Group() {
        this.id = UUID.randomUUID().toString();
        this.studentIds = new ArrayList<>();
        this.status = GroupStatus.FORMING;
        this.minCapacity = 5;
        this.maxCapacity = 15;
    }

    public Group(String name, ArtDiscipline discipline, String teacherId, int minCapacity, int maxCapacity) {
        this();
        this.name = name;
        this.discipline = discipline;
        this.teacherId = teacherId;
        this.minCapacity = minCapacity;
        this.maxCapacity = maxCapacity;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ArtDiscipline getDiscipline() { return discipline; }
    public void setDiscipline(ArtDiscipline discipline) { this.discipline = discipline; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public int getMinCapacity() { return minCapacity; }
    public void setMinCapacity(int minCapacity) { this.minCapacity = minCapacity; }
    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public List<String> getStudentIds() { return studentIds; }
    public void setStudentIds(List<String> studentIds) { this.studentIds = studentIds; }
    public GroupStatus getStatus() { return status; }
    public void setStatus(GroupStatus status) { this.status = status; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public String getAgeRange() { return ageRange; }
    public void setAgeRange(String ageRange) { this.ageRange = ageRange; }
    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }

    // ===== Ключова логіка контролю наповненості =====

    /** Поточна кількість учнів у групі */
    public int getCurrentSize() { return studentIds.size(); }

    /** Кількість вільних місць */
    public int getAvailableSlots() { return Math.max(0, maxCapacity - studentIds.size()); }

    /** Відсоток наповненості групи */
    public double getFillRate() {
        if (maxCapacity == 0) return 0.0;
        return (double) studentIds.size() / maxCapacity * 100.0;
    }

    /** Чи переповнена група */
    public boolean isOverfilled() { return studentIds.size() > maxCapacity; }

    /** Чи недоукомплектована група */
    public boolean isUnderfilled() { return studentIds.size() < minCapacity; }

    /** Чи заповнена група до максимуму */
    public boolean isFull() { return studentIds.size() >= maxCapacity; }

    /** Чи можна додати учня */
    public boolean canEnroll() { return studentIds.size() < maxCapacity &&
            status != GroupStatus.CLOSED && status != GroupStatus.SUSPENDED; }

    /**
     * Автоматичне оновлення статусу групи на основі наповненості
     * @return true якщо статус змінився
     */
    public boolean autoUpdateStatus() {
        if (status == GroupStatus.CLOSED || status == GroupStatus.SUSPENDED) {
            return false;
        }
        GroupStatus newStatus;
        int size = studentIds.size();
        if (size >= maxCapacity) {
            newStatus = GroupStatus.FULL;
        } else if (size < minCapacity && size > 0) {
            newStatus = GroupStatus.UNDERFILLED;
        } else if (size == 0) {
            newStatus = GroupStatus.FORMING;
        } else {
            newStatus = GroupStatus.ACTIVE;
        }
        if (newStatus != status) {
            status = newStatus;
            return true;
        }
        return false;
    }

    /** Додати учня до групи */
    public boolean addStudent(String studentId) {
        if (!canEnroll() || studentIds.contains(studentId)) return false;
        studentIds.add(studentId);
        autoUpdateStatus();
        return true;
    }

    /** Видалити учня з групи */
    public boolean removeStudent(String studentId) {
        boolean removed = studentIds.remove(studentId);
        if (removed) autoUpdateStatus();
        return removed;
    }

    /** Отримати текстовий опис наповненості */
    public String getCapacityDescription() {
        return String.format("%d/%d (%.0f%%) - %s",
                getCurrentSize(), maxCapacity, getFillRate(), status.getDisplayName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Group)) return false;
        Group group = (Group) o;
        return Objects.equals(id, group.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("Група{id='%s', назва='%s', дисципліна=%s, наповненість=%s}",
                id, name, discipline.getDisplayName(), getCapacityDescription());
    }
}
