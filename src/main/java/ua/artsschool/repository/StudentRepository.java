package ua.artsschool.repository;

import ua.artsschool.model.Student;
import ua.artsschool.exception.EntityNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Репозиторій для зберігання даних учнів (in-memory)
 */
public class StudentRepository {
    private final Map<String, Student> storage = new LinkedHashMap<>();

    public Student save(Student student) {
        storage.put(student.getId(), student);
        return student;
    }

    public Optional<Student> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Student getById(String id) {
        return findById(id).orElseThrow(() -> new EntityNotFoundException("Учень", id));
    }

    public List<Student> findAll() {
        return new ArrayList<>(storage.values());
    }

    public List<Student> findByName(String query) {
        String lq = query.toLowerCase();
        return storage.values().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(lq)
                        || s.getFirstName().toLowerCase().contains(lq)
                        || s.getLastName().toLowerCase().contains(lq))
                .collect(Collectors.toList());
    }

    public List<Student> findActive() {
        return storage.values().stream()
                .filter(s -> s.getStatus() == Student.StudentStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public void delete(String id) {
        if (!storage.containsKey(id)) {
            throw new EntityNotFoundException("Учень", id);
        }
        storage.remove(id);
    }

    public int count() { return storage.size(); }

    public boolean exists(String id) { return storage.containsKey(id); }
}
