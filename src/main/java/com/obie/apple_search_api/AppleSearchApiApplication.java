package com.obie.apple_search_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class AppleSearchApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(AppleSearchApiApplication.class, args);
	}

}
