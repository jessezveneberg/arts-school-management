package ua.artsschool.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Модель викладача школи мистецтв
 */
public class Teacher {
    private String id;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private List<ArtDiscipline> disciplines;
    private boolean active;

    public Teacher() {
        this.id = UUID.randomUUID().toString();
        this.disciplines = new ArrayList<>();
        this.active = true;
    }

    public Teacher(String firstName, String lastName, String phone, String email) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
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
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<ArtDiscipline> getDisciplines() { return disciplines; }
    public void setDisciplines(List<ArtDiscipline> disciplines) { this.disciplines = disciplines; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getFullName() { return lastName + " " + firstName; }

    public void addDiscipline(ArtDiscipline discipline) {
        if (!disciplines.contains(discipline)) {
            disciplines.add(discipline);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Teacher)) return false;
        Teacher teacher = (Teacher) o;
        return Objects.equals(id, teacher.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("Викладач{id='%s', ПІБ='%s', дисципліни=%s}", id, getFullName(), disciplines);
    }
}
