package org.example.nowspringboot1;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("org.example.nowspringboot1.mapper")
@SpringBootApplication
public class NowSpringBoot1Application {
    public static void main(String[] args) {
        SpringApplication.run(NowSpringBoot1Application.class, args);
    }
}
