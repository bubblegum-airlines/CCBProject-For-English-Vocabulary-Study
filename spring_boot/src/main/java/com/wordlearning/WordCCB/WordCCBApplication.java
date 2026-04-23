package com.wordlearning.WordCCB;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@MapperScan("com.wordlearning.WordCCB.mapper")
@EnableCaching
public class WordCCBApplication {

    public static void main(String[] args) {
        SpringApplication.run(WordCCBApplication.class, args);
    }

}