package com.hello.asset;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@EnableJpaAuditing
@SpringBootApplication
public class AssetOauthJwtApplication {

    private static final String SYSTEM = "SYSTEM";

	public static void main(String[] args) {
		SpringApplication.run(AssetOauthJwtApplication.class, args);
	}

    /**
     * JPA Auditing을 위한 현재 사용자 정보 제공
     * SecurityContext에서 인증된 사용자의 eno를 반환하며, 미인증 시 "SYSTEM" 반환
     *
     * @return 현재 사용자의 eno 또는 "SYSTEM"
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .filter(auth -> !(auth instanceof AnonymousAuthenticationToken))
                .map(Authentication::getName)
                .or(() -> Optional.of(SYSTEM));
    }
}
