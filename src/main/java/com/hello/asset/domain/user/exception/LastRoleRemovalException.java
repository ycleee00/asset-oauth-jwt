package com.hello.asset.domain.user.exception;

public class LastRoleRemovalException extends RuntimeException {

    /**
     * 지정된 메시지로 LastRoleRemovalException을 생성
     *
     * @param message 예외 메시지
     */
    public LastRoleRemovalException(String message) {
        super(message);
    }
}