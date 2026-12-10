package com.example.employee_management.common;

public enum ErrorCode {
    EMPLOYEE_NOT_FOUND("error.employee.not-found"),
    DEPARTMENT_NOT_FOUND("error.department.not-found"),
    USERNAME_ALREADY_EXISTS("error.username.already-exists"),
    PASSWORD_TOO_LONG("error.password.too-long");

    private final String messageKey;

    ErrorCode(String messageKey) {
        this.messageKey = messageKey;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
