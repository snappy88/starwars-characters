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

    @Test
    void searchesCharacterNamesIgnoringCase() {
        CharacterService service = new CharacterService(() -> List.of(
                new StarWarsCharacter("Luke Skywalker", Map.of()),
                new StarWarsCharacter("Leia Organa", Map.of())));

        CharacterListResult result = service.searchCharacters("LUKE");

        assertEquals(List.of("Luke Skywalker"), result.characters().stream()
                .map(StarWarsCharacter::name).toList());
    }

    @Test
    void returnsAllCharactersForBlankSearchText() {
        List<StarWarsCharacter> expected = List.of(new StarWarsCharacter("Yoda", Map.of()));
        CharacterService service = new CharacterService(() -> expected);

        CharacterListResult result = service.searchCharacters("  ");

        assertEquals(expected, result.characters());
    }

    @Test
    void returnsAllCharactersForMissingSearchText() {
        List<StarWarsCharacter> expected = List.of(new StarWarsCharacter("Yoda", Map.of()));
        CharacterService service = new CharacterService(() -> expected);

        CharacterListResult result = service.searchCharacters(null);

        assertEquals(expected, result.characters());
    }

    @Test
    void preservesLoadingErrorsDuringSearch() {
        CharacterService service = new CharacterService(() -> {
            throw new IllegalStateException("unavailable");
        });

        CharacterListResult result = service.searchCharacters("luke");

        assertTrue(result.error());
        assertTrue(result.characters().isEmpty());
    }
}
