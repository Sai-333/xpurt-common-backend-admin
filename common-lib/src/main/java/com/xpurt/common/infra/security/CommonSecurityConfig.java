package com.xpurt.common.infra.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Common security configuration helper.
 * Not a @Configuration - services should create their own SecurityConfig using this pattern.
 */
public class CommonSecurityConfig {
    // This is a helper class, not a Spring configuration
    // Services should create their own SecurityConfig following the pattern in service SecurityConfig classes
}

