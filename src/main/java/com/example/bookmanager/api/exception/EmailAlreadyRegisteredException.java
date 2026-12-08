package com.example.bookmanager.api.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {
    public EmailAlreadyRegisteredException() {
        super("이미 가입된 이메일입니다.");
    }
}
