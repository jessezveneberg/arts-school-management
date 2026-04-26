package ua.artsschool.repository;

import ua.artsschool.model.Enrollment;
import ua.artsschool.exception.EntityNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Репозиторій зарахувань (in-memory)
 */
public class EnrollmentRepository {
    private final Map<String, Enrollment> storage = new LinkedHashMap<>();

    public Enrollment save(Enrollment enrollment) {
        storage.put(enrollment.getId(), enrollment);
        return enrollment;
    }

    public Optional<Enrollment> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Enrollment getById(String id) {
        return findById(id).orElseThrow(() -> new EntityNotFoundException("Зарахування", id));
    }

    public List<Enrollment> findAll() { return new ArrayList<>(storage.values()); }

    public List<Enrollment> findByStudentId(String studentId) {
        return storage.values().stream()
                .filter(e -> studentId.equals(e.getStudentId()))
                .collect(Collectors.toList());
    }

    public List<Enrollment> findByGroupId(String groupId) {
        return storage.values().stream()
                .filter(e -> groupId.equals(e.getGroupId()))
                .collect(Collectors.toList());
    }

    public Optional<Enrollment> findActiveByStudentAndGroup(String studentId, String groupId) {
        return storage.values().stream()
                .filter(e -> studentId.equals(e.getStudentId())
                        && groupId.equals(e.getGroupId())
                        && e.getStatus() == Enrollment.EnrollmentStatus.ACTIVE)
                .findFirst();
    }

    public boolean isStudentEnrolledInGroup(String studentId, String groupId) {
        return findActiveByStudentAndGroup(studentId, groupId).isPresent();
    }

    public int count() { return storage.size(); }
}
