package ua.ntu.dept.service;

/**
 * Порушення бізнес-правила, повідомлення якого можна показати користувачу
 * (наприклад, «Групу не можна видалити, поки в ній є студенти»).
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
