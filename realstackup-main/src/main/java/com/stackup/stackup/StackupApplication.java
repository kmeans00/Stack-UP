package com.stackup.stackup;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.stackup.stackup.mapper")
public class StackupApplication {

	public static void main(String[] args) {
		SpringApplication.run(StackupApplication.class, args);
	}

}
