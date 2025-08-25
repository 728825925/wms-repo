package com.yueshu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//@SpringBootApplication(scanBasePackages = "com.yueshu")
//@SpringBootApplication
@SpringBootApplication
@MapperScan("com.yueshu.*.*.mapper")  // 精确到 mapper 包
public class YueShuBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(YueShuBootApplication.class, args);
    }

}
