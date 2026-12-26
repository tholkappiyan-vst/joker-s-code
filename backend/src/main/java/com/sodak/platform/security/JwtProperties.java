package com.sodak.platform.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sodak.jwt")
public class JwtProperties {
    private String secret;
    private int accessTokenExpiryMinutes = 15;
    private int refreshTokenExpiryDays = 7;
    private String issuer = "sodak-platform";
    private String audience = "sodak-client";
}