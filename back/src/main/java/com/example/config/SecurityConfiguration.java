package com.example.config;

import com.alibaba.fastjson.JSONObject;
import com.example.entity.RestBean;
import com.example.service.AuthorizeService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


import java.util.Collection;


@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Resource
    AuthorizeService authorizeService;
    @Bean
    public RoleFilter roleFilter() {
        return new RoleFilter();
    }
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfiguration.class);


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.addFilterAfter(roleFilter(), SecurityContextHolderFilter.class);

        return http
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/api/auth/**", "/api/areas/**").permitAll()
                        .requestMatchers("/api/user/**").hasRole("USER")
                        .requestMatchers("/api/merchant/**").hasRole("MERCHANT")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            logger.warn("认证失败： {}", request.getRequestURI());
                            try {
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                response.setContentType("application/json;charset=UTF-8");
                                String json = JSONObject.toJSONString(RestBean.failure(401, "Session expired"));
                                response.getWriter().write(json);
                            } catch (Exception e) {
                                logger.error("处理认证失败响应时出现异常", e);
                                try {
                                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                                    response.getWriter().write("{\"code\": 500, \"message\": \"Internal Server Error\"}");
                                } catch (Exception ex) {
                                    logger.error("设置内部服务器错误响应时出现异常", ex);
                                }
                            }
                        })
                        .accessDeniedHandler(customAccessDeniedHandler())
                )
                .formLogin(form -> form
                        .loginProcessingUrl("/api/auth/login")
                        .successHandler(this::onAuthenticationSuccess)
                        .failureHandler(this::onAuthenticationFailure))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .permitAll()
                        .logoutSuccessHandler(this::onAuthenticationSuccess))
//                .sessionManagement(session -> session
//                        .sessionFixation().migrateSession()
//
//                )
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // 添加 CORS 配置
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOriginPattern("http://localhost:5173");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        System.out.println("CORS 配置已加载: " + configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManagerBean(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(authorizeService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
        authenticationManagerBuilder.authenticationProvider(daoAuthenticationProvider);
        return authenticationManagerBuilder.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.Authentication authentication) {
        response.setCharacterEncoding("UTF-8");

        try {
            if (request.getRequestURI().endsWith("/login")) {
                // 获取用户角色
                Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
                String role = "";
                for (GrantedAuthority authority : authorities) {
                    if (authority.getAuthority().startsWith("ROLE_")) {
                        role = authority.getAuthority().substring(5);
                        break;
                    }
                }

                // 获取或创建 session
                HttpSession session = request.getSession(true);

                session.setAttribute("username", authentication.getName());
                session.setAttribute("role", role);
                session.setMaxInactiveInterval(3600);
                System.out.println("登陆时，Session ID: " + session.getId());
                System.out.println("登陆时，在session中的用户名 " + session.getAttribute("username"));
                System.out.println("登陆时，在session中的角色： " + session.getAttribute("role"));
                Cookie[] cookies = request.getCookies();
                if (cookies != null) {
                    for (Cookie cookie : cookies) {
                        if ("JSESSIONID".equals(cookie.getName())) {
                            // 处理 JSESSIONID
                            String sessionId = cookie.getValue();
                            logger.info("JSESSIONID: {}", sessionId);
                        }
                    }
                }else{logger.info("cookies为空");}
                response.getWriter().write(JSONObject.toJSONString(RestBean.success("登录成功！角色: " + role)));

            } else if (request.getRequestURI().endsWith("/logout")) {
                // 销毁 session
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                   logger.info("会话已销毁");
                }
                response.getWriter().write(JSONObject.toJSONString(RestBean.success("退出成功！")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.AuthenticationException exception) {
        response.setCharacterEncoding("UTF-8");
        try {

           logger.error("登录失败，原因: {}", exception.getMessage());
            response.getWriter().write(JSONObject.toJSONString(RestBean.failure(401, exception.getMessage())));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // **新增 Bean**：监听 Session 事件
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();

    }

//     注册自定义的 AccessDeniedHandler
    @Bean("customAccessDeniedHandlerV2")
    public AccessDeniedHandler customAccessDeniedHandler() {
        return new CustomAccessDeniedHandler();
    }

}