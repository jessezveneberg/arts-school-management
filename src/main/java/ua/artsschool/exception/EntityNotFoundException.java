package ua.artsschool.exception;

public class EntityNotFoundException extends ArtsSchoolException {
    public EntityNotFoundException(String entityType, String id) {
        super(entityType + " з ID '" + id + "' не знайдено");
    }
}
