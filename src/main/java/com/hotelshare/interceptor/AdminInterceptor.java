package com.hotelshare.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        Integer role = (Integer) request.getAttribute("role");
        
        if (role == null || role != 1) {
            response.setStatus(403);
            response.getWriter().write("{\"code\":403,\"message\":\"无权访问，需要管理员权限\"}");
            return false;
        }
        
        return true;
    }
}
