package com.muybaby.botsecuritydemo;

import com.muybaby.botsecuritydemo.util.PasswordUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PasswordGeneratorTest {

    @Test
    void generatePasswords() {
        System.out.println("=== 生成BCrypt加密密码 ===");
        System.out.println();
        
        // 生成admin123的加密密码
        String adminPassword = "admin123";
        String encodedAdminPassword = PasswordUtil.encode(adminPassword);
        System.out.println("admin用户:");
        System.out.println("  明文密码: " + adminPassword);
        System.out.println("  加密密码: " + encodedAdminPassword);
        System.out.println("  验证结果: " + PasswordUtil.matches(adminPassword, encodedAdminPassword));
        System.out.println();
        
        // 生成user123的加密密码
        String userPassword = "user123";
        String encodedUserPassword = PasswordUtil.encode(userPassword);
        System.out.println("user用户:");
        System.out.println("  明文密码: " + userPassword);
        System.out.println("  加密密码: " + encodedUserPassword);
        System.out.println("  验证结果: " + PasswordUtil.matches(userPassword, encodedUserPassword));
        System.out.println();
        
        // 测试其他密码
        String testPassword = "123456";
        String encodedTestPassword = PasswordUtil.encode(testPassword);
        System.out.println("测试密码:");
        System.out.println("  明文密码: " + testPassword);
        System.out.println("  加密密码: " + encodedTestPassword);
        System.out.println("  验证结果: " + PasswordUtil.matches(testPassword, encodedTestPassword));
        System.out.println();
        
        System.out.println("SQL更新语句:");
        System.out.println("----------------------------------------");
        System.out.println("UPDATE sys_user SET password = '" + encodedAdminPassword + "' WHERE username = 'admin';");
        System.out.println("UPDATE sys_user SET password = '" + encodedUserPassword + "' WHERE username = 'user';");
    }
}
