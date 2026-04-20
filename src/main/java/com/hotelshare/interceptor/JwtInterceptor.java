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
            "/api/upload",
            "/api/test",
            "/api/demand/search"
    );

    private boolean isExcludedPath(String path) {
        for (String excludedPath : excludedPaths) {
            if (path.equals(excludedPath) || path.startsWith(excludedPath + "?")) {
                return true;
            }
        }
        
        if (path.matches("^/api/post/\\d+$")) {
            return true;
        }
        
        if (path.matches("^/api/post/\\d+/comments.*$")) {
            return true;
        }
        
        if (path.matches("^/api/demand/\\d+$")) {
            return true;
        }
        
        return false;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String path = request.getServletPath();
        logger.info("===== JwtInterceptor Debug =====");
        logger.info("Request path: {}", path);
        logger.info("Request method: {}", request.getMethod());
        
        if (path.equals("/api/user/register") || path.equals("/api/user/login")) {
            logger.info("Register or login request, allowing access");
            return true;
        }

        if (isExcludedPath(path)) {
            logger.info("Path excluded (no auth required): {}", path);
            return true;
        }
        
        logger.info("Path requires authentication: {}", path);

        String token = request.getHeader("Authorization");
        logger.info("Authorization header: {}", token != null ? token.substring(0, Math.min(30, token.length())) + "..." : "NULL");
        
        if (token == null || !token.startsWith("Bearer ")) {
            logger.warn("Token is null or invalid format");
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"message\":\"未提供有效的认证令牌\"}");
            return false;
        }
        
        token = token.substring(7);
        logger.info("Token extracted (first 30 chars): {}", token.substring(0, Math.min(30, token.length())) + "...");
        
        try {
            logger.info("Validating token...");
            if (!jwtUtil.validateToken(token)) {
                logger.warn("Token validation failed: token is invalid or expired");
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"message\":\"认证令牌无效或已过期\"}");
                return false;
            }
            logger.info("Token validation successful");
        } catch (Exception e) {
            logger.error("Token validation error: {}", e.getMessage(), e);
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"message\":\"认证令牌无效: " + e.getMessage() + "\"}");
            return false;
        }
        
        Integer userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        Integer role = jwtUtil.getRoleFromToken(token);
        
        logger.info("User info from token - userId: {}, username: {}, role: {}", userId, username, role);
        logger.info("================================");
        
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("role", role);
        
        return true;
    }
}
