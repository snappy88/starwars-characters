package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomeControllerTest {
    @Test
    void displaysCharactersWithoutAnErrorForSuccessfulLoading() {
        StarWarsCharacter character = new StarWarsCharacter("Leia Organa", Map.of("Role", "General"));
        RecordingView view = new RecordingView();

        new HomeController(new CharacterService(() -> List.of(character)), view).navigateHome();

        assertEquals(List.of(character), view.characters);
        assertTrue(view.errors.isEmpty());
    }

    @Test
    void displaysAnEmptyListAndNotificationWhenLoadingFails() {
        RecordingView view = new RecordingView();

        new HomeController(new CharacterService(() -> {
            throw new IllegalStateException("unavailable");
        }), view).navigateHome();

        assertTrue(view.characters.isEmpty());
        assertEquals(List.of("An error has occurred"), view.errors);
    }

    private static final class RecordingView implements HomeView {
        private List<StarWarsCharacter> characters = List.of();
        private List<String> errors = List.of();

        @Override
        public void displayCharacters(List<StarWarsCharacter> characters) {
            this.characters = List.copyOf(characters);
        }

        @Override
        public void displayError(String message) {
            errors = List.of(message);
        }
    }
}
