package com.muybaby.botsecuritydemo.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密工具类
 * 用于生成BCrypt加密密码和验证密码
 */
public class PasswordUtil {
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    /**
     * 加密明文密码
     * @param rawPassword 明文密码
     * @return BCrypt加密后的密码
     */
    public static String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
    
    /**
     * 验证密码
     * @param rawPassword 明文密码
     * @param encodedPassword 加密后的密码
     * @return 密码是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
    
    /**
     * 主方法用于测试和生成密码
     * 使用方式: java PasswordUtil <明文密码>
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("=== 密码加密工具 ===");
            System.out.println();
            
            // 测试默认密码
            String adminPassword = "admin123";
            String userPassword = "user123";
            
            System.out.println("测试密码加密:");
            System.out.println("----------------------------------------");
            
            // 生成admin123的加密密码
            String encodedAdminPassword = encode(adminPassword);
            System.out.println("明文密码: " + adminPassword);
            System.out.println("加密密码: " + encodedAdminPassword);
            System.out.println();
            
            // 生成user123的加密密码
            String encodedUserPassword = encode(userPassword);
            System.out.println("明文密码: " + userPassword);
            System.out.println("加密密码: " + encodedUserPassword);
            System.out.println();
            
            // 验证密码
            System.out.println("验证密码:");
            System.out.println("----------------------------------------");
            System.out.println("admin123 验证结果: " + matches(adminPassword, encodedAdminPassword));
            System.out.println("user123 验证结果: " + matches(userPassword, encodedUserPassword));
            System.out.println();
            
            // 交叉验证(应该失败)
            System.out.println("交叉验证(应该失败):");
            System.out.println("----------------------------------------");
            System.out.println("用admin123验证user123的密码: " + matches(adminPassword, encodedUserPassword));
            System.out.println("用user123验证admin123的密码: " + matches(userPassword, encodedAdminPassword));
            System.out.println();
            
            System.out.println("提示: 可以使用命令行参数指定要加密的密码");
            System.out.println("示例: java PasswordUtil myPassword");
        } else {
            // 使用命令行参数
            String password = args[0];
            String encoded = encode(password);
            System.out.println("明文密码: " + password);
            System.out.println("加密密码: " + encoded);
            System.out.println();
            System.out.println("验证测试: " + matches(password, encoded));
        }
    }
}
