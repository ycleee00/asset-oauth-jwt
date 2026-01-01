package com.hello.asset.domain.user.exception;

public class RoleNotFoundException extends RuntimeException {

    /**
     * 지정된 메시지로 RoleNotFoundException을 생성
     *
     * @param message 예외 메시지
     */
    public RoleNotFoundException(String message) {
        super(message);
    }
}