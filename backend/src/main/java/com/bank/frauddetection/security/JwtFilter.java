package com.bank.frauddetection.security;

import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader =
                request.getHeader(
                        "Authorization");

        if (authHeader == null
                || !authHeader.startsWith(
                "Bearer ")) {

            filterChain.doFilter(
                    request,
                    response);

            return;
        }

        String token =
                authHeader.substring(7);

        String email;

        try {
            email = jwtService.extractUsername(token);

        } catch (JwtException | IllegalArgumentException ex) {

            // Expired, tampered with, or malformed: reject cleanly instead of
            // letting the exception surface as a 500.
            unauthorized(response, "Invalid or expired token");

            return;
        }

        if (email != null
                && SecurityContextHolder
                .getContext()
                .getAuthentication()
                == null) {

            Optional<User> account =
                    userRepository.findByEmail(email);

            if (account.isEmpty()) {

                // Token is validly signed but the account is gone.
                unauthorized(response, "Account no longer exists");

                return;
            }

            User user = account.get();

            // Authorities come from the database, never from the token claim, so that
            // approving or revoking admin access takes effect on the very next request
            // instead of waiting for the token to expire.
            List<SimpleGrantedAuthority>
                    authorities =
                    List.of(
                            new SimpleGrantedAuthority(
                                    "ROLE_" + user.getRole().name()));

            UsernamePasswordAuthenticationToken
                    authToken =
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            authorities);

            authToken.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(
                                    request));

            SecurityContextHolder
                    .getContext()
                    .setAuthentication(
                            authToken);
        }

        filterChain.doFilter(
                request,
                response);
    }

    /**
     * Writes the 401 directly rather than calling {@code sendError}, which would trigger
     * a container ERROR dispatch to /error and get re-evaluated by the authorization
     * rules — turning this into a misleading 403.
     */
    private void unauthorized(
            HttpServletResponse response,
            String message)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        response.getWriter().write(
                "{\"timestamp\":\"" + LocalDateTime.now() + "\","
                        + "\"status\":401,"
                        + "\"error\":\"Unauthorized\","
                        + "\"message\":\"" + message + "\"}");

        response.getWriter().flush();
    }
}
