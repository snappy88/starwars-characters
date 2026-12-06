package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryCharacterRepositoryTest {
    @Test
    void providesTheDefaultCharactersAndTheirAttributes() {
        List<StarWarsCharacter> characters = new InMemoryCharacterRepository().findCharacters();

        assertEquals(5, characters.size());
        assertEquals("Jedi", characters.get(0).attributes().get("Role"));
        assertEquals("General", characters.get(1).attributes().get("Role"));
        assertEquals("Smuggler", characters.get(2).attributes().get("Role"));
        assertEquals("Sith Lord", characters.get(3).attributes().get("Role"));
        assertEquals("Jedi Master", characters.get(4).attributes().get("Role"));
    }
}
