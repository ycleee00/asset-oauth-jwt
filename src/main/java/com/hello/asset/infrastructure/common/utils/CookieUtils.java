package com.hello.asset.infrastructure.common.utils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Arrays;
import java.util.Optional;

public class CookieUtils {

    /**
     * 요청에서 특정 이름의 쿠키를 조회
     *
     * @param request HTTP 요청 객체
     * @param name    조회할 쿠키 이름
     * @return 조회된 쿠키를 담은 Optional 객체
     */
    public static Optional<Cookie> getCookie(HttpServletRequest request, String name) {
        return Optional.ofNullable(request.getCookies()).stream()
                .flatMap(Arrays::stream)
                .filter(cookie -> name.equals(cookie.getName()))
                .findFirst();
    }

    /**
     * 보안 쿠키를 생성
     * MaxAge=86400(24시간), Secure=true, HttpOnly=true 설정
     *
     * @param name  쿠키 이름
     * @param value 쿠키 값
     * @return 생성된 쿠키 객체
     */
    public static Cookie createCookie(String name, String value) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(86400);
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        return cookie;
    }

    /**
     * 쿠키를 삭제하기 위한 만료된 쿠키를 생성
     * MaxAge=0으로 설정하여 즉시 만료
     *
     * @param name  쿠키 이름
     * @param value 쿠키 값
     * @return 만료된 쿠키 객체
     */
    public static Cookie deleteCookie(String name, String value) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        return cookie;
    }
}
