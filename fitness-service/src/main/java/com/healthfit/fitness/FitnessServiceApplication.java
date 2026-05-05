package com.healthfit.fitness;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableFeignClients
@ComponentScan(basePackages = {"com.healthfit.fitness", "com.healthfit.common"})
public class FitnessServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(FitnessServiceApplication.class, args);
    }
}
