package com.hello.asset.interfaces.rest.auth;

import com.hello.asset.application.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 로그아웃 처리
     *
     * @param request  HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @return 성공 메시지
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(request, response);
        return ResponseEntity.status(response.getStatus()).body("success");
    }

    /**
     * 리프레시 토큰을 사용하여 새로운 액세스/리프레시 토큰 재발급
     *
     * @param request  HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @return 성공 또는 실패 메시지
     */
    @PostMapping("/reissue-token")
    public ResponseEntity<String> reissueToken(HttpServletRequest request, HttpServletResponse response) {
        authService.reissueToken(request, response);

        int status = response.getStatus();
        if (status != HttpStatus.OK.value()) {
            return ResponseEntity.status(status).body("Token reissue failed");
        }

        return ResponseEntity.ok().body("success");
    }

    /**
     * OAuth2 콜백 후 생성된 임시 코드를 액세스 토큰으로 교환
     *
     * @param request 코드를 포함한 요청 본문
     * @return 액세스 토큰 또는 에러 메시지
     */
    @PostMapping("/exchange-token")
    public ResponseEntity<Map<String, String>> exchangeToken(@RequestBody Map<String, String> request) {
        String accessCode = request.get("code");
        if (!StringUtils.hasText(accessCode)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Code is required"));
        }

        String accessToken = authService.getExchangeToken(accessCode);
        if (!StringUtils.hasText(accessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid or expired code"));
        }

        return ResponseEntity.ok().body(Map.of("access", accessToken));
    }
}
