package com.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAccessDeniedHandler.class);

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            logger.info("权限验证时的 Session ID: {}", session.getId());
            logger.info("权限验证时 Session 中的用户名: {}", session.getAttribute("username"));
            logger.info("权限验证时 Session 中的角色: {}", session.getAttribute("role"));
        } else {
            logger.info("权限验证时 Session 已失效");
        }
        // 处理权限拒绝的逻辑
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
    }
}
