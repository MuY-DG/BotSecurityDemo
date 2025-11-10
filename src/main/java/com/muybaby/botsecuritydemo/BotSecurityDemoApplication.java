package com.muybaby.botsecuritydemo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Bot Security Demo API",
                version = "1.0.0",
                description = "权限后台成员管理系统接口文档",
                contact = @Contact(
                        name = "MuyBaby",
                        email = "admin@example.com"
                )
        )
)
public class BotSecurityDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(BotSecurityDemoApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("Bot Security Demo 启动成功!");
        System.out.println("Swagger文档: http://localhost:8080/swagger-ui.html");
        System.out.println("默认管理员账号: admin / admin123");
        System.out.println("默认用户账号: user / user123");
        System.out.println("========================================\n");
    }

}
