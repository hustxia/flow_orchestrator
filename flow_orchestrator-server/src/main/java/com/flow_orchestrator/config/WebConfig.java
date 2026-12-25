package com.flow_orchestrator.config;

import com.flow_orchestrator.common.BizException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class WebConfig {

    public static final String DEMO_TOKEN = "flow-demo-token";

    @Bean
    public OncePerRequestFilter authFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected boolean shouldNotFilter(HttpServletRequest request) {
                String p = request.getRequestURI();
                return p.equals("/api/auth/login") || p.startsWith("/api/wf/callbacks/")
                        || p.startsWith("/api/wf/mock/")
                        || p.equals("/error") || p.startsWith("/actuator");
            }

            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                String header = request.getHeader("Authorization");
                String token = header != null && header.startsWith("Bearer ") ? header.substring(7) : request.getHeader("X-Flow-Token");
                if (!DEMO_TOKEN.equals(token)) {
                    response.setStatus(200);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    response.getWriter().write("{\"code\":401,\"msg\":\"未登录或令牌无效\",\"data\":null}");
                    return;
                }
                chain.doFilter(request, response);
            }
        };
    }
}
