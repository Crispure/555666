package com.hotelshare.interceptor;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.hotelshare.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(JwtInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    private final List<String> excludedPaths = Arrays.asList(
            "/api/user/register",
            "/api/user/login",
            "/api/hotel",
            "/api/room",
            "/api/post/list",
            "/api/post/",
            "/api/upload",
            "/api/test"
    );

    private boolean isExcludedPath(String path) {
        for (String excludedPath : excludedPaths) {
            if (path.startsWith(excludedPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String path = request.getServletPath();
        logger.debug("Request path: {}", path);
        
        if (path.equals("/api/user/register") || path.equals("/api/user/login")) {
            logger.debug("Register or login request, allowing access");
            return true;
        }

        if (isExcludedPath(path)) {
            logger.debug("Path excluded: {}", path);
            return true;
        }

        String token = request.getHeader("Authorization");
        
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"message\":\"未提供有效的认证令牌\"}");
            return false;
        }
        
        token = token.substring(7);
        logger.debug("Token received: {}", token);
        
        try {
            logger.debug("Attempting to validate token...");
            if (!jwtUtil.validateToken(token)) {
                logger.warn("Token validation failed: token is invalid or expired");
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"message\":\"认证令牌无效或已过期\"}");
                return false;
            }
            logger.debug("Token validation successful");
        } catch (Exception e) {
            logger.error("Token validation error: {}", e.getMessage(), e);
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"message\":\"认证令牌无效: " + e.getMessage() + "\"}");
            return false;
        }
        
        request.setAttribute("userId", jwtUtil.getUserIdFromToken(token));
        request.setAttribute("username", jwtUtil.getUsernameFromToken(token));
        request.setAttribute("role", jwtUtil.getRoleFromToken(token));
        
        return true;
    }
}
