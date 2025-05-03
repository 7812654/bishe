package com.example.service.impl;

public class RoleContextHolder {
    // 定义一个 ThreadLocal 变量，用于存储角色信息
    private static final ThreadLocal<String> roleHolder = new ThreadLocal<>();

    // 设置角色信息的方法
    public static void setRole(String role) {
        roleHolder.set(role);
    }

    // 获取角色信息的方法
    public static String getRole() {
        return roleHolder.get();
    }

    // 清除角色信息的方法
    public static void clear() {
        roleHolder.remove();
    }
}
