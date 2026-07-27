package com.bash.kudishieldcore;

import org.springframework.boot.SpringApplication;

public class TestKudishieldCoreApplication {

	public static void main(String[] args) {
		SpringApplication.from(KudishieldCoreApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
