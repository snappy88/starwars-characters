package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StarWarsCharacterTest {
    @Test
    void exposesOnlyHttpAttributesAsLinks() {
        StarWarsCharacter character = new StarWarsCharacter("Luke Skywalker", Map.of(
                "Homeworld", "https://swapi.dev/api/planets/1/",
                "Species", "Human",
                "Profile", "http://example.test/luke"));

        assertEquals(Set.of(
                new CharacterAttribute("Homeworld", "https://swapi.dev/api/planets/1/"),
                new CharacterAttribute("Profile", "http://example.test/luke")), Set.copyOf(character.linkAttributes()));
    }

    @Test
    void hasNoLinksWhenAllAttributesArePlainText() {
        StarWarsCharacter character = new StarWarsCharacter("Yoda", Map.of("Role", "Jedi Master"));

        assertEquals(List.of(), character.linkAttributes());
    }
}
