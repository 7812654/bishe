package com.example.service.impl;

import com.example.entity.Account;

import com.example.mapper.UserMapper;
import com.example.service.AuthorizeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class AuthorizeServiceImpl implements AuthorizeService {

    @Value("${spring.mail.username}")
    String from;
    @Resource
    UserMapper mapper;
    @Resource
    MailSender mailSender;
    @Resource
    StringRedisTemplate template;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();




    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null) {
            throw new UsernameNotFoundException("用户名不能为空");
        }
        String role = RoleContextHolder.getRole();
        if (role == null) {
            throw new UsernameNotFoundException("未获取到用户角色信息");
        }
        Account account = mapper.findAccountByNameOrEmailAndRole(username, role);
        if (account == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }

        return User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .roles(account.getRole())
                .build();
    }

    @Override
    public String sendMail(String email, String sessionTd, int flag,String role) {


        String key = "email:" + sessionTd + ":" + email + ":" + role;

        if (mapper.findAccountByNameOrEmailAndRole(email, role) != null && flag == 1) {
            return "此邮箱已被该角色注册";
        } else if (mapper.findAccountByNameOrEmailAndRole(email, role) == null && flag == 0) {
            return "此邮箱未以该角色注册，请先注册";
        }
        if (Boolean.TRUE.equals(template.hasKey(key))) {
            Long expire = Optional.ofNullable(template.getExpire(key, TimeUnit.SECONDS)).orElse(0L);
            if (expire > 120) {
                return "请求频繁，请稍后再试";
            }
        }
        Random random = new Random();
        int code = random.nextInt(899999) + 100000;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("民宿管理系统注册账户验证邮件 - " + role);
        if("USER".equals(role)){
            message.setText("您正在对民宿管理系统的【 用户 】身份进行注册操作，验证码用于身份验证\n您的验证码为：" + code + "\n验证码有效时间为3分钟\n请勿将验证码泄露给他人");
        }else if("MERCHANT".equals(role)){
            message.setText("您正在对民宿管理系统的【 商家 】身份进行注册操作，验证码用于身份验证\n您的验证码为：" + code + "\n验证码有效时间为3分钟\n请勿将验证码泄露给他人");
        }else if("ADMIN".equals(role)){
            message.setText("您正在对民宿管理系统的【 管理员 】身份进行注册操作，验证码用于身份验证\n您的验证码为：" + code + "\n验证码有效时间为3分钟\n请勿将验证码泄露给他人");
        }


        try {
            mailSender.send(message);
            template.opsForValue().set(key, String.valueOf(code), 3, TimeUnit.MINUTES);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return "邮件发送失败，请检查邮件地址是否正确";
        }
    }

    @Override
    public String Register(String username, String email, String code, String password, String sessionTd, String role) {

        String key = "email:" + sessionTd + ":" + email + ":" + role;
        if (Boolean.TRUE.equals(template.hasKey(key))) {
            String s = template.opsForValue().get(key);
            if (s.equals(code)) {
                password = encoder.encode(password);

                if (mapper.createAccount(username, password, email, role) == 1) {
                    return null;
                } else {
                    return "内部错误，请联系管理员";
                }
            } else {
                return "验证码错误，请检查是否正确";
            }
        } else {
            return "验证码已失效，请重新发送";
        }
    }

    @Override
    public String SearchAccount(String email, String code, String sessionTd, String role) {

        String key = "email:" + sessionTd + ":" + email + ":" + role;
        if (Boolean.TRUE.equals(template.hasKey(key))) {
            String s = template.opsForValue().get(key);
            if (s.equals(code)) {
                return null;
            } else {
                return "验证码错误，请核对邮箱后重试";
            }
        } else {
            return "验证码已失效，请重新发送";
        }
    }



}