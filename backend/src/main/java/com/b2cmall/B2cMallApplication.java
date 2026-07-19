package com.b2cmall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.b2cmall.mapper")
public class B2cMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(B2cMallApplication.class, args);
    }
}
