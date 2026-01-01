package com.hello.asset.infrastructure.security.filter;

import com.hello.asset.application.user.dto.UserCacheDto;
import com.hello.asset.application.user.UserCacheService;
import com.hello.asset.infrastructure.security.jwt.dto.OAuth2UserDto;
import com.hello.asset.infrastructure.security.oauth.handler.CustomAuthenticationEntryPoint;
import com.hello.asset.infrastructure.security.oauth.model.CustomOAuth2User;
import com.hello.asset.infrastructure.security.jwt.provider.JwtProvider;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final UserCacheService userCacheService;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTHORIZATION = "Authorization";

    /**
     * JWT 인증 필터를 적용하지 않을 URI 확인
     * OAuth2 인증, API 인증 엔드포인트, 에러 페이지는 필터 적용 제외
     *
     * @param request HTTP 요청 객체
     * @return 필터를 건너뛰어야 하면 true
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();

        return uri.startsWith("/oauth2/")
                || uri.startsWith("/api/auth/")
                || uri.equals("/error/")
                || uri.equals("/");
    }

    /**
     * JWT 토큰 검증 및 인증 처리
     * Authorization 헤더에서 Bearer 토큰을 추출하여 검증 후 SecurityContext에 인증 정보 설정
     *
     * @param request     HTTP 요청 객체
     * @param response    HTTP 응답 객체
     * @param filterChain 필터 체인
     * @throws ServletException 서블릿 예외
     * @throws IOException      입출력 예외
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String accessToken = header.substring(BEARER_PREFIX.length());

            if (!jwtProvider.isValid(accessToken)) {
                sendAuthenticationFailureResponse(request, response, "Invalid JWT token");
                return;
            }

            String category = jwtProvider.getCategory(accessToken);
            if (!"access".equals(category)) {
                sendAuthenticationFailureResponse(request, response, "Invalid token category: " + category);
                return;
            }

            String userEno = jwtProvider.getSubject(accessToken);
            if (userEno == null || userEno.isEmpty()) {
                sendAuthenticationFailureResponse(request, response, "Invalid token subject");
                return;
            }

            UserCacheDto userCacheDto = userCacheService.findByEno(userEno);
            if (userCacheDto == null) {
                sendAuthenticationFailureResponse(request, response, "User not found");
                return;
            }

            OAuth2UserDto oAuth2UserDto = UserCacheDto.toDto(userCacheDto);
            CustomOAuth2User principal = new CustomOAuth2User(oAuth2UserDto);

            Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        } catch (JwtException e) {
            log.error("JWT processing error: {}", e.getMessage());
            sendAuthenticationFailureResponse(request, response, "JWT token error: " + e.getMessage());
        } catch (AuthenticationException e) {
            log.error("Authentication error: {}", e.getMessage());
            authenticationEntryPoint.commence(request, response, e);
        } catch (Exception e) {
            log.error("Unexpected error during authentication: {}", e.getMessage(), e);
            sendAuthenticationFailureResponse(request, response, "Authentication failed");
        }
    }

    /**
     * 인증 실패 처리
     *
     * @param request  HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @param message  실패 메시지
     * @throws IOException 입출력 예외
     */
    private void sendAuthenticationFailureResponse(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        AuthenticationException authException = new AuthenticationException(message) {};
        authenticationEntryPoint.commence(request, response, authException);
    }
}
