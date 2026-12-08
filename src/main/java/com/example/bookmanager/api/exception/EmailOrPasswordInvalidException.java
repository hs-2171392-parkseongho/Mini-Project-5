package com.example.bookmanager.api.exception;

public class EmailOrPasswordInvalidException extends RuntimeException {
    public EmailOrPasswordInvalidException() {
        super("이메일 또는 비밀번호가 올바르지 않습니다.");
    }
}
