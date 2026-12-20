package dev.loadcoord.loadcoord_api;

import org.springframework.boot.SpringApplication;

public class TestLoadcoordApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(LoadcoordApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
