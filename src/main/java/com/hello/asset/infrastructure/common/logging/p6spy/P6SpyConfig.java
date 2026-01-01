package com.hello.asset.infrastructure.common.logging.p6spy;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class P6SpyConfig {

    /**
     * P6Spy 이벤트 리스너 빈 생성
     *
     * @return P6SpyEventListener 인스턴스
     */
    @Bean
    public P6SpyEventListener p6SpyCustomEventListener() {
        return new P6SpyEventListener();
    }

    /**
     * P6Spy 포맷터 빈 생성
     *
     * @return P6SpyFormatter 인스턴스
     */
    @Bean
    public P6SpyFormatter p6SpyCustomFormatter() {
        return new P6SpyFormatter();
    }
}
