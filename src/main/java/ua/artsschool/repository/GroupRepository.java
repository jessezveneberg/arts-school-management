package ua.artsschool.repository;

import ua.artsschool.model.ArtDiscipline;
import ua.artsschool.model.Group;
import ua.artsschool.exception.EntityNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Репозиторій для зберігання даних груп (in-memory)
 */
public class GroupRepository {
    private final Map<String, Group> storage = new LinkedHashMap<>();

    public Group save(Group group) {
        storage.put(group.getId(), group);
        return group;
    }

    public Optional<Group> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Group getById(String id) {
        return findById(id).orElseThrow(() -> new EntityNotFoundException("Група", id));
    }

    public List<Group> findAll() {
        return new ArrayList<>(storage.values());
    }

    public List<Group> findByDiscipline(ArtDiscipline discipline) {
        return storage.values().stream()
                .filter(g -> g.getDiscipline() == discipline)
                .collect(Collectors.toList());
    }

    public List<Group> findByStatus(Group.GroupStatus status) {
        return storage.values().stream()
                .filter(g -> g.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Group> findByTeacherId(String teacherId) {
        return storage.values().stream()
                .filter(g -> teacherId.equals(g.getTeacherId()))
                .collect(Collectors.toList());
    }

    public List<Group> findAvailable() {
        return storage.values().stream()
                .filter(Group::canEnroll)
                .collect(Collectors.toList());
    }

    public List<Group> findUnderfilled() {
        return storage.values().stream()
                .filter(Group::isUnderfilled)
                .filter(g -> g.getStatus() != Group.GroupStatus.CLOSED)
                .collect(Collectors.toList());
    }

    public List<Group> findFull() {
        return storage.values().stream()
                .filter(Group::isFull)
                .collect(Collectors.toList());
    }

    public void delete(String id) {
        if (!storage.containsKey(id)) throw new EntityNotFoundException("Група", id);
        storage.remove(id);
    }

    public int count() { return storage.size(); }

    public boolean exists(String id) { return storage.containsKey(id); }
}
