package com.bridge.quanment;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class QuanmentApplication {

    public static void main(String[] args) {
        // Load .env variables into System properties before Spring starts
        File envFile = new File(".env");
        if (envFile.exists()) {
            Dotenv.configure()
                    .ignoreIfMalformed()
                    .ignoreIfMissing()
                    .load()
                    .entries()
                    .forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
        }
        
        SpringApplication.run(QuanmentApplication.class, args);
    }

}
