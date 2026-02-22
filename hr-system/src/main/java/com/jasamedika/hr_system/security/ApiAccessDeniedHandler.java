package com.jasamedika.hr_system.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class ApiAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        response.setStatus(HttpStatus.NOT_IMPLEMENTED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        long timestamp = Instant.now().getEpochSecond();
        int status = HttpStatus.NOT_IMPLEMENTED.value();
        String message = "Anda tidak memiliki hak akses untuk endpoint ini.";
        String path = request.getRequestURI();

        response.getWriter().write(
            "{\"timestamp\":" + timestamp
                + ",\"status\":" + status
                + ",\"message\":\"" + escapeJson(message) + "\""
                + ",\"path\":\"" + escapeJson(path) + "\"}"
        );
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
