package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CharacterServiceTest {
    @Test
    void loadsCharactersFromTheRepository() {
        List<StarWarsCharacter> expected = List.of(new StarWarsCharacter("Luke Skywalker", Map.of()));
        CharacterService service = new CharacterService(() -> expected);

        CharacterListResult result = service.loadCharacters();

        assertEquals(expected, result.characters());
        assertFalse(result.error());
    }

    @Test
    void returnsAnEmptySuccessfulResultWhenTheRepositoryIsEmpty() {
        CharacterService service = new CharacterService(List::of);

        CharacterListResult result = service.loadCharacters();

        assertTrue(result.characters().isEmpty());
        assertFalse(result.error());
    }

    @Test
    void returnsAnErrorResultWhenTheRepositoryFails() {
        CharacterService service = new CharacterService(() -> {
            throw new IllegalStateException("unavailable");
        });

        CharacterListResult result = service.loadCharacters();

        assertTrue(result.characters().isEmpty());
        assertTrue(result.error());
    }
}
