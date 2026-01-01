package com.hello.asset.application.user.dto;

import com.hello.asset.domain.user.model.RoleType;
import lombok.*;

public class UserDto {

    /**
     * 사용자 역할 관리 요청 DTO
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserRoleRequest {
        private String eno;
        private RoleType roleType;
    }

    /**
     * 사용자 삭제 요청 DTO
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeleteUserRequest {
        private String eno;
    }

    /**
     * 사용자 캐시 무효 요청 DTO
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EvictCacheRequest {
        private String eno;
    }
}