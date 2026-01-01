package com.hello.asset.domain.user.exception;

public class DuplicateRoleException extends RuntimeException {

    /**
     * 지정된 메시지로 DuplicateRoleException을 생성
     *
     * @param message 예외 메시지
     */
    public DuplicateRoleException(String message) {
        super(message);
    }
}