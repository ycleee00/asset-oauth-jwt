package com.hello.asset.infrastructure.common.logging.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestMdcFilter extends OncePerRequestFilter {

    private final String serviceName;

    public RequestMdcFilter(@Value("${spring.application.name:unknown}") String serviceName) {
        this.serviceName = serviceName;
    }

    /**
     * 요청 정보를 MDC에 등록하여 로그 추적을 위한 컨텍스트를 설정
     * traceId, serviceName, clientIp, httpMethod, requestUri를 MDC에 추가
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

        long startTime = System.currentTimeMillis();

        try {
            String traceId = getOrCreateTraceId(request);

            MDC.put("traceId", traceId);
            MDC.put("serviceName", serviceName);
            MDC.put("clientIp", getClientIp(request));
            MDC.put("httpMethod", request.getMethod());
            MDC.put("requestUri", request.getRequestURI());

            response.setHeader("X-Trace-Id", traceId);
            request.setAttribute("startTime", startTime);

            filterChain.doFilter(request, response);
        } finally {
            // MDC clear는 SecurityMdcFilter에서 수행
        }
    }

    /**
     * 요청 헤더에서 traceId를 가져오거나 새로 생성
     * 헤더에 X-Trace-Id가 없으면 16자리 UUID 생성
     *
     * @param request HTTP 요청 객체
     * @return traceId 문자열
     */
    private String getOrCreateTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        return (traceId == null || traceId.isBlank())
                ? UUID.randomUUID().toString().replace("-", "").substring(0, 16)
                : traceId;
    }

    /**
     * 클라이언트의 실제 IP 주소를 추출
     * X-Forwarded-For 헤더가 있으면 첫 번째 IP 사용, 없으면 RemoteAddr 사용
     *
     * @param request HTTP 요청 객체
     * @return 클라이언트 IP 주소
     */
    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        return (xff != null) ? xff.split(",")[0].trim() : request.getRemoteAddr();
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
