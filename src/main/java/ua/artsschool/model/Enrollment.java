package ua.artsschool.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Модель зарахування учня до групи
 */
public class Enrollment {
    private String id;
    private String studentId;
    private String groupId;
    private LocalDate enrollmentDate;
    private LocalDate withdrawalDate;
    private EnrollmentStatus status;
    private String notes;

    public enum EnrollmentStatus {
        ACTIVE("Активне"),
        COMPLETED("Завершено"),
        WITHDRAWN("Відраховано"),
        TRANSFERRED("Переведено");

        private final String displayName;
        EnrollmentStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public Enrollment() {
        this.id = UUID.randomUUID().toString();
        this.enrollmentDate = LocalDate.now();
        this.status = EnrollmentStatus.ACTIVE;
    }

    public Enrollment(String studentId, String groupId) {
        this();
        this.studentId = studentId;
        this.groupId = groupId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    public LocalDate getWithdrawalDate() { return withdrawalDate; }
    public void setWithdrawalDate(LocalDate withdrawalDate) { this.withdrawalDate = withdrawalDate; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment)) return false;
        Enrollment that = (Enrollment) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("Зарахування{studentId='%s', groupId='%s', дата='%s', статус=%s}",
                studentId, groupId, enrollmentDate, status.getDisplayName());
    }
}
