package com.aidevtool.project;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import picocli.CommandLine;

@SpringBootApplication
public class AidevtoolApplication implements CommandLineRunner {
	private final AiDevTool aiDevTool;
	public AidevtoolApplication(AiDevTool aiDevTool){
		this.aiDevTool = aiDevTool;
	}
	public static void main(String[] args) {

		//SpringApplication.run(AidevtoolApplication.class, args);
		SpringApplication app = new SpringApplication(AidevtoolApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		app.run(args);
	}
	@Override
	public void run(String... args) throws Exception {
		// 🚀 2. Pass the Spring-managed bean to Picocli!
		int exitCode = new CommandLine(aiDevTool).execute(args);
		System.exit(exitCode);
	}
}
