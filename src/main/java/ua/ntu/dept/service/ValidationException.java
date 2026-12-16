package ua.ntu.dept.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Помилки серверної валідації даних форми: поле → повідомлення.
 * Ключ {@value #FORM} позначає помилку, що стосується всієї форми.
 */
public class ValidationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public static final String FORM = "form";

    private final transient Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super(errors.values().iterator().next());
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public ValidationException(String field, String message) {
        this(Collections.singletonMap(field, message));
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
