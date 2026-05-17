package it.vistafamiglia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class VistafamilgiaApplication {


	public static void main(String[] args) {
		SpringApplication.run(VistafamilgiaApplication.class, args);
	}
}