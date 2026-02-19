package com.groupstory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableCaching
public class GroupStoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(GroupStoryApplication.class, args);
    }

}
