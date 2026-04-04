package com.example.generativechat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Langchain4jSampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(Langchain4jSampleApplication.class, args);
    }
}

