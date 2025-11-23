package com.xpurt.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication(scanBasePackages = "com.xpurt")
@EnableKafka
public class SearchWorkerApplication {
    public static void main(String[] args) {
        SpringApplication.run(SearchWorkerApplication.class, args);
    }
}

