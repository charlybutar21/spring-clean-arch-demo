package com.bank.transfer.frameworks.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.bank.transfer")
@EnableJpaRepositories(basePackages = "com.bank.transfer.frameworks.db")
@EntityScan(basePackages = "com.bank.transfer.frameworks.db")
public class BankTransferApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankTransferApplication.class, args);
	}

}
