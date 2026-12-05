package com.liminalarc.starwars;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public final class CharacterApplication {
    private CharacterApplication() {
    }

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(CharacterApplication.class);
        application.setWebApplicationType(org.springframework.boot.WebApplicationType.NONE);
        application.setHeadless(false);
        application.run(args);
    }
}
