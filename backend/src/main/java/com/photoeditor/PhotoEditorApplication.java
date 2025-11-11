package com.photoeditor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PhotoEditorApplication {
    public static void main(String[] args) {
        SpringApplication.run(PhotoEditorApplication.class, args);
    }
}

