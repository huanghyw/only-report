package com.onlyreport;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.onlyreport.mapper")
public class OnlyReportApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlyReportApplication.class, args);
        System.out.println("====================================");
        System.out.println("  Only-Report 启动成功!");
        System.out.println("  API文档: http://localhost:8080/swagger-ui.html");
        System.out.println("====================================");
    }
}
