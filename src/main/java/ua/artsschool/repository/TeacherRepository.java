package ua.artsschool.repository;

import ua.artsschool.model.ArtDiscipline;
import ua.artsschool.model.Teacher;
import ua.artsschool.exception.EntityNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Репозиторій для зберігання даних викладачів (in-memory)
 */
public class TeacherRepository {
    private final Map<String, Teacher> storage = new LinkedHashMap<>();

    public Teacher save(Teacher teacher) {
        storage.put(teacher.getId(), teacher);
        return teacher;
    }

    public Optional<Teacher> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Teacher getById(String id) {
        return findById(id).orElseThrow(() -> new EntityNotFoundException("Викладач", id));
    }

    public List<Teacher> findAll() {
        return new ArrayList<>(storage.values());
    }

    public List<Teacher> findActive() {
        return storage.values().stream()
                .filter(Teacher::isActive)
                .collect(Collectors.toList());
    }

    public List<Teacher> findByDiscipline(ArtDiscipline discipline) {
        return storage.values().stream()
                .filter(t -> t.getDisciplines().contains(discipline) && t.isActive())
                .collect(Collectors.toList());
    }

    public void delete(String id) {
        if (!storage.containsKey(id)) throw new EntityNotFoundException("Викладач", id);
        storage.remove(id);
    }

    public int count() { return storage.size(); }

    public boolean exists(String id) { return storage.containsKey(id); }
}
