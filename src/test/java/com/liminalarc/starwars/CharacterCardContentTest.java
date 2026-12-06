package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CharacterCardContentTest {
    @Test
    void includesEachAttributeAsTextAfterTheCharacterName() {
        StarWarsCharacter character = new StarWarsCharacter(
                "Luke Skywalker", Map.of("Species", "Human", "Role", "Jedi"));

        List<String> content = CharacterCardContent.textFor(character);

        assertEquals(3, content.size());
        assertEquals("Luke Skywalker", content.get(0));
        org.junit.jupiter.api.Assertions.assertTrue(content.contains("Species: Human"));
        org.junit.jupiter.api.Assertions.assertTrue(content.contains("Role: Jedi"));
    }

    @Test
    void includesOnlyTheNameWhenTheCharacterHasNoAttributes() {
        List<String> content = CharacterCardContent.textFor(
                new StarWarsCharacter("Yoda", Map.of()));

        assertEquals(List.of("Yoda"), content);
    }
}
