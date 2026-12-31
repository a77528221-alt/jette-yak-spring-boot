package com.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** 프로그램 시작점. 기존 web.xml과 Spring XML 설정을 대신한다. */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.app.mapper")
public class JetteYakApplication {

    public static void main(String[] args) {
        SpringApplication.run(JetteYakApplication.class, args);
    }
}
