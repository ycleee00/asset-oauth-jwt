package com.hello.asset.infrastructure.common.logging.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class SecurityMdcFilter extends OncePerRequestFilter {

    /**
     * 요청 처리 후 인증 정보와 응답 정보를 MDC에 추가하고 로그 출력
     * userId, responseStatus, elapsedTime을 MDC에 추가 후 MDC 정리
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

        try {
            filterChain.doFilter(request, response);
        } finally {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()
                    && !"anonymousUser".equals(auth.getName())) {
                MDC.put("userId", auth.getName());
            }

            MDC.put("responseStatus", String.valueOf(response.getStatus()));

            Long startTime = (Long) request.getAttribute("startTime");
            if (startTime != null) {
                MDC.put("elapsedTime", String.valueOf(System.currentTimeMillis() - startTime));
            }

            log.info("HTTP request completed");

            MDC.clear();
        }
    }

    /**
     * 정적 리소스 요청에 대해서는 필터 적용을 건너뜀
     *
     * @param request HTTP 요청 객체
     * @return 필터를 건너뛰어야 하면 true
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();

        if (contextPath != null && !contextPath.isEmpty()) {
            uri = uri.substring(contextPath.length());
        }

        return uri.startsWith("/css")
                || uri.startsWith("/js")
                || uri.startsWith("/images")
                || uri.startsWith("/favicon");
    }
}
