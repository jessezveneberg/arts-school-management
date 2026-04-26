package ua.artsschool.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Модель учня школи мистецтв
 */
public class Student {
    private String id;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String parentName;
    private String parentPhone;
    private StudentStatus status;

    public enum StudentStatus {
        ACTIVE("Активний"),
        INACTIVE("Неактивний"),
        SUSPENDED("Призупинений");

        private final String displayName;
        StudentStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public Student() {
        this.id = UUID.randomUUID().toString();
        this.status = StudentStatus.ACTIVE;
    }

    public Student(String firstName, String lastName, LocalDate birthDate, String phone, String email) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.phone = phone;
        this.email = email;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }
    public String getParentPhone() { return parentPhone; }
    public void setParentPhone(String parentPhone) { this.parentPhone = parentPhone; }
    public StudentStatus getStatus() { return status; }
    public void setStatus(StudentStatus status) { this.status = status; }

    public String getFullName() { return lastName + " " + firstName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("Учень{id='%s', ПІБ='%s', статус=%s}", id, getFullName(), status.getDisplayName());
    }
}
