package com.indentia.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class IndentiaApplication {

    public static void main(String[] args) {
        SpringApplication.run(IndentiaApplication.class, args);
    }
}
