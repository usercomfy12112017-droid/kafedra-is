package ua.ntu.dept.web;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import ua.ntu.dept.service.ValidationException;

/**
 * Зчитування полів HTML-форми з накопиченням помилок розбору та валідації.
 */
public class Form {

    private final HttpServletRequest request;
    private final Map<String, String> errors = new LinkedHashMap<>();

    public Form(HttpServletRequest request) {
        this.request = request;
    }

    public String text(String name) {
        String v = request.getParameter(name);
        return v == null ? "" : v.trim();
    }

    /** Текст або null, якщо поле порожнє. */
    public String optional(String name) {
        String v = text(name);
        return v.isEmpty() ? null : v;
    }

    /** Ідентифікатор або null (порожнє чи некоректне значення). */
    public Long id(String name) {
        String v = text(name);
        if (v.isEmpty() || v.length() > 18) {
            return null;
        }
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Ціле число; якщо значення некоректне, записує помилку й повертає 0. */
    public int integer(String name, String label) {
        String v = text(name);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            errors.putIfAbsent(name, "Поле «" + label + "» має бути цілим числом");
            return 0;
        }
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void merge(ValidationException e) {
        e.getErrors().forEach(errors::putIfAbsent);
    }
}
