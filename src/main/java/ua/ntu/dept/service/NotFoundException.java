package ua.ntu.dept.service;

/**
 * Запитаний запис не існує (відповідь HTTP 404).
 */
public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
