package org.example.service;

// Ошибка проверки данных (бизнес-правило нарушено): текст показывается пользователю
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
