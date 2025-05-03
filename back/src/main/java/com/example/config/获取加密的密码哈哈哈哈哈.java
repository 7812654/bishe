package com.example.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class 获取加密的密码哈哈哈哈哈 {
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "1" ;
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("加密好了！！原始密码是："+rawPassword+"加密后的密码是"+encodedPassword);
    }
}
