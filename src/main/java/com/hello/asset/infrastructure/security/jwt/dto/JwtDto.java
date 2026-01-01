package com.hello.asset.infrastructure.security.jwt.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtDto {

    private String secret;
    private Access access = new Access();
    private Refresh refresh = new Refresh();

    @Getter
    @Setter
    public static class Access {
        private Long expireTime = 900_000L;
    }

    @Getter
    @Setter
    public static class Refresh {
        private Long expireTime = 86_400_000L;
    }
}
