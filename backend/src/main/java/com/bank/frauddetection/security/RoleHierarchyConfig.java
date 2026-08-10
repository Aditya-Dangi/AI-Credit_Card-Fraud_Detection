package com.bank.frauddetection.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;

/**
 * Single source of truth for role implication.
 *
 * <p>SUPER_ADMIN implies ADMIN, so every existing {@code hasRole('ADMIN')} rule keeps
 * working for super administrators without duplicating role checks at each call site.
 *
 * <p>CUSTOMER is deliberately left out of the hierarchy: administrators are not
 * customers, and implying it would silently widen access to customer-scoped rules.
 */
@Configuration
public class RoleHierarchyConfig {

    @Bean
    public RoleHierarchy roleHierarchy() {

        return RoleHierarchyImpl.withDefaultRolePrefix()
                .role("SUPER_ADMIN").implies("ADMIN")
                .build();
    }

    /**
     * Applies the hierarchy to {@code @PreAuthorize} evaluation. Must be static so it is
     * created before the method-security infrastructure it configures.
     */
    @Bean
    static MethodSecurityExpressionHandler methodSecurityExpressionHandler(
            RoleHierarchy roleHierarchy) {

        DefaultMethodSecurityExpressionHandler handler =
                new DefaultMethodSecurityExpressionHandler();

        handler.setRoleHierarchy(roleHierarchy);

        return handler;
    }
}
