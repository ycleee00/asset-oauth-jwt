package com.hello.asset.domain.user.dto;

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
        /**
         * 사용자 고유번호
         */
        private String eno;

        /**
         * 역할
         */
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
        /**
         * 사용자 고유번호
         */
        private String eno;
    }

    /**
     * 사용자 캐시 무효화 요청 DTO
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EvictCacheRequest {
        /**
         * 사용자 고유번호
         */
        private String eno;
    }
}