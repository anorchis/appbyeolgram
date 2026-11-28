package org.zerock.board;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class Chap13NewApplication {

    public static void main(String[] args) {
        SpringApplication.run(Chap13NewApplication.class, args);
    }

}
