package com.example.controller;

import com.example.entity.RestBean;
import com.example.mapper.UserMapper;
import com.example.service.AuthorizeService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.Length;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthorizeController {

    private final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    @Resource
    AuthorizeService service;
    @Resource
    UserMapper mapper;


    @PostMapping("/valid-email")
    public RestBean<String> validEmail(
            @Pattern(regexp = EMAIL_PATTERN) @RequestParam("email") String email,
            @RequestParam("flag") int flag,
            @RequestParam("role") String role,
            HttpSession session) {

        String s = service.sendMail(email, session.getId(), flag,role);
        if (s == null)
            return RestBean.success("邮件已发送，请注意查收");
        else
            return RestBean.failure(400, s);
    }

    @PostMapping("/register")
    public RestBean<String> register(
            @Pattern(regexp = EMAIL_PATTERN) @RequestParam("email") String email,
            @Length(min = 6, max = 6) @RequestParam("code") String code,
            @RequestParam("password") String password,
            @RequestParam("name") String username,
            @RequestParam("role") String role,
            HttpSession session) {

        String sessionId = session.getId();
        String s = service.Register(username, email, code, password, sessionId,role);
        if (s == null)
            return RestBean.success("注册成功");
        else
            return RestBean.failure(400, "注册失败: " + s);
    }

    @PostMapping("/ForgetPassword")
    public RestBean<String> ForgetPassword(
            @Pattern(regexp = EMAIL_PATTERN) @RequestParam("email") String email,
            @Length(min = 6, max = 6) @RequestParam("code") String code,
            @RequestParam("role") String role,
            HttpSession session) {

        String sessionId = session.getId();
        String s = service.SearchAccount(email, code, sessionId, role);
        if (s == null)
            return RestBean.success("验证码正确");
        else
            return RestBean.failure(400, s);
    }

    @PostMapping("/ForgetPassword2")
    public RestBean<String> ForgetPassword2(
            @RequestParam("name") String name,
            @RequestParam("password") String password,
            @RequestParam("email") String email) {

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String encodePassword = passwordEncoder.encode(password);

        if (mapper.updateUser(name, encodePassword, email) == 1)
            return RestBean.success("修改成功");
        else
            return RestBean.failure(400, "修改失败");
    }


}