package com.hello.asset.infrastructure.security.oauth.handler;

import com.hello.asset.application.auth.AuthService;
import com.hello.asset.infrastructure.security.jwt.dto.JwtDto;
import com.hello.asset.infrastructure.security.oauth.model.CustomOAuth2User;
import com.hello.asset.infrastructure.security.jwt.provider.JwtProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.hello.asset.infrastructure.common.utils.CookieUtils.createCookie;

@Component
@RequiredArgsConstructor
public class CustomSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtProvider jwtProvider;
    private final JwtDto jwtDto;
    private final AuthService authService;

    private static final long ACCESS_EXPIRE = 60_000L;

    /**
     * OAuth2 인증 성공 시 JWT 토큰 생성 및 프론트엔드로 리다이렉트
     * 액세스 토큰은 임시 코드로 Redis에 저장 후 code를 쿼리 파라미터로 전달
     * 리프레시 토큰은 쿠키로 전달
     *
     * @param request        HTTP 요청 객체
     * @param response       HTTP 응답 객체
     * @param authentication 인증 객체
     * @throws IOException 입출력 예외
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
        List<String> roles = getRoles(authentication);

        String accessToken = jwtProvider.createAccessToken(oAuth2User.getName(), roles).getValue();
        String refreshToken = jwtProvider.createRefreshToken(oAuth2User.getName(), roles).getValue();

        String[] codes = authService.saveTokensAndGetCodes(accessToken, refreshToken, ACCESS_EXPIRE, jwtDto.getRefresh().getExpireTime());
        String accessCode = codes[0];
        String refreshCode = codes[1];

        response.addCookie(createCookie("refresh", refreshCode));
        response.setStatus(HttpStatus.OK.value());
        response.sendRedirect("http://localhost:3000/auth/callback?code=" + accessCode);
    }

    /**
     * 인증 객체에서 사용자 역할 목록 추출
     *
     * @param authentication 인증 객체
     * @return 역할 문자열 리스트
     */
    private List<String> getRoles(Authentication authentication) {
        return Optional.ofNullable(authentication)
                .map(Authentication::getAuthorities)
                .orElse(List.of())
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }
}
