package com.hello.asset.infrastructure.common.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public class IdUtils {

    private static final String CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    /**
     * SHA-256 해시를 사용하여 12자리 고유 식별자(eno)를 생성
     * 입력값을 SHA-256으로 해싱 후 62진수 문자열로 변환
     *
     * @param var 해시할 입력 문자열
     * @return 12자리 영숫자 문자열
     * @throws RuntimeException SHA-256 알고리즘을 찾을 수 없는 경우
     */
    public static String generateEno(String var) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(var.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 12; i++) {
                int idx = (hash[i] & 0xFF) % 62;
                sb.append(CHARS.charAt(idx));
            }

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 하이픈이 제거된 UUID 문자열을 생성
     *
     * @return 32자리 UUID 문자열 (하이픈 제거)
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
}
