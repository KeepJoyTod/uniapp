package com.amberstudio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class AmberStudioApplication {
    public static void main(String[] args) {
        SpringApplication.run(AmberStudioApplication.class, args);
    }
}