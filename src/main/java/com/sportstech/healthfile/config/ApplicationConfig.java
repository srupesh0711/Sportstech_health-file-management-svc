package com.sportstech.healthfile.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = { "com.sportstech.healthfile.repository" })
@ComponentScan(basePackages = {
		"com.sportstech.config" }, excludeFilters = @ComponentScan.Filter(type = FilterType.ASPECTJ, pattern = "com.sportstech.config.logging"))
public class ApplicationConfig {

	@Bean("fixedThreadPool")
	ExecutorService fixedThreadPool() {
		return Executors.newFixedThreadPool(8);
	}

}
