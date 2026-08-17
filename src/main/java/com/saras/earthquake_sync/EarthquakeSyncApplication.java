package com.saras.earthquake_sync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Enables the background worker scheduler
public class EarthquakeSyncApplication {

    public static void main(String[] args) {
        SpringApplication.run(EarthquakeSyncApplication.class, args);
    }
}