package com.bank.frauddetection.security.authz;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Grants access to approved administrators.
 *
 * <p>SUPER_ADMIN satisfies this too, via the role hierarchy declared in
 * {@link com.bank.frauddetection.security.RoleHierarchyConfig}.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('ADMIN')")
public @interface RequireAdmin {
}
