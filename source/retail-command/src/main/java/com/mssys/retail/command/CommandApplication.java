package com.mssys.retail.command;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {"com.mssys.retail.command"})
public class CommandApplication {
	public static void main(String[] args) {
		SpringApplication.run(CommandApplication.class, args);
	}

	@Bean
	CommandLineRunner logDb(@Value("${spring.datasource.url}") String url) {
		return args -> {
			var base = url.substring("jdbc:h2:file:".length(), url.contains(";") ? url.indexOf(';') : url.length());
			var file = java.nio.file.Paths.get(base + ".mv.db").toAbsolutePath();
			java.nio.file.Files.createDirectories(file.getParent());
			System.out.println("[H2] -> " + file);
		};
	}
}


