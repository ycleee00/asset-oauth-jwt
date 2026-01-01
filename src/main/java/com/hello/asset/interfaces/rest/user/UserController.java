package com.hello.asset.interfaces.rest.user;

import com.hello.asset.application.user.dto.UserDto;
import com.hello.asset.application.user.UserCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserCacheService userCacheService;

    /**
     * 사용자에게 역할을 추가
     *
     * @param request 사용자 역할 추가 요청 DTO
     * @return 성공 메시지
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/roles/add")
    public ResponseEntity<String> addRole(@RequestBody UserDto.UserRoleRequest request) {
        userCacheService.addUserRole(request.getEno(), request.getRoleType());
        return ResponseEntity.ok("Role added successfully");
    }

    /**
     * 사용자로부터 역할을 제거
     *
     * @param request 사용자 역할 제거 요청 DTO
     * @return 성공 메시지
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/roles/remove")
    public ResponseEntity<String> removeRole(@RequestBody UserDto.UserRoleRequest request) {
        userCacheService.removeUserRole(request.getEno(), request.getRoleType());
        return ResponseEntity.ok("Role removed successfully");
    }

    /**
     * 사용자를 삭제
     *
     * @param request 사용자 삭제 요청 DTO
     * @return 성공 메시지
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete")
    public ResponseEntity<String> deleteUser(@RequestBody UserDto.DeleteUserRequest request) {
        userCacheService.deleteUser(request.getEno());
        return ResponseEntity.ok("User deleted successfully");
    }

    /**
     * 특정 사용자의 캐시를 무효
     *
     * @param request 캐시 무효 요청 DTO
     * @return 성공 메시지
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cache/evict")
    public ResponseEntity<String> evictUserCache(@RequestBody UserDto.EvictCacheRequest request) {
        userCacheService.evictCache(request.getEno());
        return ResponseEntity.ok("User cache evicted successfully");
    }

    /**
     * 모든 사용자 캐시를 무효
     *
     * @return 성공 메시지
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cache/evict-all")
    public ResponseEntity<String> evictAllCache() {
        userCacheService.evictAllCache();
        return ResponseEntity.ok("All user cache evicted successfully");
    }
}