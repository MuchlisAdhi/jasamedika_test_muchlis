package com.jasamedika.hr_system.security;

import com.jasamedika.hr_system.data.entity.UserAccount;
import com.jasamedika.hr_system.data.repository.UserAccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserAccountRepository userAccountRepository;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    public AuthTokenFilter(
        TokenService tokenService,
        UserAccountRepository userAccountRepository,
        AuthenticationEntryPoint authenticationEntryPoint
    ) {
        this.tokenService = tokenService;
        this.userAccountRepository = userAccountRepository;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getRequestURI();
        String servletPath = request.getServletPath();
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
            || path.startsWith("/api/auth/init-data")
            || path.startsWith("/api/auth/login")
            || path.startsWith("/uploads/photos/")
            || path.contains("/uploads/photos/")
            || servletPath.startsWith("/uploads/photos/")
            || path.equals("/error");
    }

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    )
        throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.isBlank()) {
            authenticationEntryPoint.commence(
                request,
                response,
                new InsufficientAuthenticationException("Header Authorization wajib diisi.")
            );
            return;
        }

        if (!authHeader.startsWith("Bearer ")) {
            authenticationEntryPoint.commence(
                request,
                response,
                new InsufficientAuthenticationException("Format Authorization harus Bearer <token>.")
            );
            return;
        }

        String token = authHeader.substring(7);
        String idUser = tokenService
            .validateAndExtractUserId(token)
            .orElse(null);

        if (idUser == null) {
            authenticationEntryPoint.commence(
                request,
                response,
                new InsufficientAuthenticationException("Token tidak valid atau sudah kedaluwarsa.")
            );
            return;
        }

        UserAccount user = userAccountRepository.findById(idUser).orElse(null);
        if (user == null) {
            authenticationEntryPoint.commence(
                request,
                response,
                new InsufficientAuthenticationException("User pada token tidak ditemukan.")
            );
            return;
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            user.getIdUser(),
            null,
            List.of(new SimpleGrantedAuthority("ROLE_" + user.getProfile().name()))
        );
        authentication.setDetails(user.getIdUser());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
