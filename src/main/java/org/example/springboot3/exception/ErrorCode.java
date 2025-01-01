package org.example.springboot3.exception;

public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "UNCATEGORIZED_EXCEPTION"),
    INVALID_MESSAGE_KEY(1001, "INVALID_MESSAGE_KEY"),
    USER_EXISTED(1002, "User already existed"),
    USERNAME_INVALID(1003, "Username must be at lest 3 characters"),
    PASSWORD_INVALID(1004, "Password must be at lest 8 characters"),
    USER_NOT_EXIST(1005, "User dose not exist"),
    UNAUTHORIZED(1006, "Unauthorized"),
    ;
    private int code;
    private String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
