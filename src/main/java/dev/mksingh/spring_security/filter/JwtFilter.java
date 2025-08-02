package dev.mksingh.spring_security.filter;

import java.io.IOException;
import java.util.Optional;

import org.jose4j.jwt.JwtClaims;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import dev.mksingh.spring_security.config.SecurityProperties;
import dev.mksingh.spring_security.service.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {
    private JWTService jwtService;
    private SecurityProperties securityProperties;

    public JwtFilter(JWTService jwtService, SecurityProperties securityProperties) {
        this.jwtService = jwtService;
        this.securityProperties = securityProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String requestPath = request.getRequestURI();

        if (securityProperties.getPublicEndpoints().contains(requestPath)) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null) {
            System.out.println("No Authorization Header found");
            throw new ServletException("No Authorization Header found");
        }

        if (!authHeader.startsWith("Bearer ")) {
            System.out.println("Invalid Authorization Header");
            throw new ServletException("Invalid Authorization Header");
        }

        String token = authHeader.substring(7);
        Optional<JwtClaims> claims = jwtService.validateToken(token);

        if (claims.isEmpty()) {
            System.out.println("Invalid token");
            throw new ServletException("Invalid token");
        }

        String username = claims.get().getClaimValue("name").toString();
        System.out.println("Valid Jwt Token and the Username: " + username);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, null,
                    null);
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        chain.doFilter(request, response);
    }
}
