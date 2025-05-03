package com.example.service;

import org.springframework.security.core.userdetails.UserDetailsService;

public interface AuthorizeService extends UserDetailsService {
    String sendMail(String email, String sessionTd,int flag,String role);//flag=1注册，flag=0忘记密码
    String Register(String username, String email, String code, String password, String sessionTd,String role) ;
    String SearchAccount(String email, String code, String sessionTd,String role) ;
}
