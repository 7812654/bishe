package com.example.config;

import org.springframework.core.SpringVersion;

public class SecurityVersionChecker {

    public static void main(String[] args) {
        // 使用Spring核心库的版本作为替代
        String springSecurityVersion = SpringVersion.getVersion();
        System.out.println("Spring Framework Version (used as fallback): " + springSecurityVersion);
    }
}
