package com.liminalarc.starwars;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.swing.SwingUtilities;

@Configuration
public class CharacterConfiguration {
    @Bean
    CharacterRepository characterRepository() {
        return new InMemoryCharacterRepository();
    }

    @Bean
    CharacterService characterService(CharacterRepository repository) {
        return new CharacterService(repository);
    }

    @Bean
    CommandLineRunner desktopRunner(CharacterService service) {
        return args -> SwingUtilities.invokeLater(() -> {
            SwingHomeView view = new SwingHomeView();
            new HomeController(service, view).navigateHome();
            view.show();
        });
    }
}
