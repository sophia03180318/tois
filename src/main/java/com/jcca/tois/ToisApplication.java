package com.jcca.tois;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@SpringBootApplication
@EnableSwagger2
@EnableAsync
@EnableScheduling
@MapperScan(basePackages = "com.jcca.**.dao")
public class ToisApplication {
    public static void main(String[] args) {
        SpringApplication.run(ToisApplication.class, args);
    }
}