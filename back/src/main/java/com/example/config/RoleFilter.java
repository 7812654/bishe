package com.example.config;
import com.example.service.impl.RoleContextHolder;
import jakarta.servlet.Filter;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;


public class RoleFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(RoleFilter.class);
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        String role = httpRequest.getParameter("role");

            RoleContextHolder.setRole(role);
            logger.info("请求的 URL: {}", httpRequest.getRequestURL());
            logger.info("请求头信息: {}", httpRequest.getHeader("Cookie"));
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            logger.info("过滤器中权限验证时的 Session ID: {}", session.getId());
            logger.info("过滤器中权限验证时 Session 中的用户名: {}", session.getAttribute("username"));
            logger.info("过滤器中权限验证时 Session 中的角色: {}", session.getAttribute("role"));
        } else {
            logger.info("过滤器中权限验证时 Session 已失效");
        }


            chain.doFilter(request, response);

    }
}