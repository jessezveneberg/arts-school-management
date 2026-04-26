package ua.artsschool.exception;

/** Базовий виняток системи */
public class ArtsSchoolException extends RuntimeException {
    public ArtsSchoolException(String message) { super(message); }
    public ArtsSchoolException(String message, Throwable cause) { super(message, cause); }
}
