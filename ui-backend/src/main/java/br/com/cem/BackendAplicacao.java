package br.com.cem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BackendAplicacao {
	public static void main(String[] args) {
		SpringApplication.run(BackendAplicacao.class, args);
	}
}
