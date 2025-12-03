package org.iclass.wos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
public class WosApplication {

	public static void main(String[] args) {
		SpringApplication.run(WosApplication.class, args);
	}
}
