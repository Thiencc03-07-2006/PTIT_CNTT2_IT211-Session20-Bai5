package com.session20_bai5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Session20Bai5Application {

    public static void main(String[] args) {
        SpringApplication.run(Session20Bai5Application.class, args);
    }

}

