package com.eventservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication(scanBasePackages = {
		"com.eventservice",
		"com.eventhub.common"
})
@EnableCaching
public class EventServiceMain {

    public static void main(String[] args) {
		SpringApplication.run(EventServiceMain.class, args);
	}

}
