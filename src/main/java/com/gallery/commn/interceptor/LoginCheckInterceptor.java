package com.gallery.commn.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class LoginCheckInterceptor implements HandlerInterceptor {
    private final ObjectMapper objectMapper;

    private static final Logger logger = LoggerFactory.getLogger(LoginCheckInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("loginMember") == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json;charset=UTF-8");

            LoginErrorResponse errorResponse = new LoginErrorResponse(false, "SESSION_EXPIRED", "로그인이 필요하거나 세션이 만료되었습니다.");

            response.getWriter().write(objectMapper.writeValueAsString(errorResponse));

            return false;
        }

        if(handler instanceof HandlerMethod handlerMethod) {
            String className = handlerMethod.getBeanType().getSimpleName();

            String methodName = handlerMethod.getMethod().getName();

            logger.info("[Controller 호출] {}.{}()", className, methodName);
            logger.info("[요청 정보] {} {}", request.getMethod(), request.getRequestURI());
        }

        // return HandlerInterceptor.super.preHandle(request, response, handler);
        return true;
    }

    private record LoginErrorResponse(boolean success, String code, String message) {

    }

}
