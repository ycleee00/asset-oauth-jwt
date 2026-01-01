package com.hello.asset.domain.user.exception;

public class UserNotFoundException extends RuntimeException {

    /**
     * 지정된 메시지로 UserNotFoundException을 생성
     *
     * @param message 예외 메시지
     */
    public UserNotFoundException(String message) {
        super(message);
    }
}