package com.atguigu.xiaozhi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.atguigu.xiaozhi.mapper")
@SpringBootApplication
public class GuiguXiaozhiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GuiguXiaozhiApplication.class, args);
    }
}
