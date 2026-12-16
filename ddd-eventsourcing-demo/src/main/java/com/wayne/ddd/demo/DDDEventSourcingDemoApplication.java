package com.wayne.ddd.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class DDDEventSourcingDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DDDEventSourcingDemoApplication.class, args);
    }

}
