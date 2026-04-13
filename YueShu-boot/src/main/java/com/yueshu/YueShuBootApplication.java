package com.yueshu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@MapperScan("com.yueshu.*.*.mapper")
public class YueShuBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(YueShuBootApplication.class, args);
    }

}
