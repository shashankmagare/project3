package com.example.weeklytest.server.security;

import com.example.weeklytest.server.entities.Role;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final JwtService jwtService;

  public JwtAuthFilter(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {
    String authHeader = request.getHeader("Authorization");
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    String token = authHeader.substring("Bearer ".length());
    try {
      Claims claims = jwtService.parseToken(token);
      Long userId = Long.parseLong(claims.getSubject());
      Role role = Role.valueOf((String) claims.get("role"));

      UserPrincipal principal = new UserPrincipal(userId, role);
      // Spring Security roles are typically represented as authorities like "ROLE_FACULTY".
      var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));

      UsernamePasswordAuthenticationToken authentication =
          new UsernamePasswordAuthenticationToken(principal, null, authorities);
      SecurityContextHolder.getContext().setAuthentication(authentication);
    } catch (Exception e) {
      // Invalid token: treat as unauthenticated.
      SecurityContextHolder.clearContext();
    }

    filterChain.doFilter(request, response);
  }
}

