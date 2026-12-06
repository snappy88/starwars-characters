package com.liminalarc.starwars;

import java.util.List;
import java.util.Map;

public final class InMemoryCharacterRepository implements CharacterRepository {
    @Override
    public List<StarWarsCharacter> findCharacters() {
        return List.of(
                new StarWarsCharacter("Luke Skywalker", Map.of(
                        "Species", "Human",
                        "Role", "Jedi",
                        "Homeworld", "https://swapi.dev/api/planets/1/")),
                new StarWarsCharacter("Leia Organa", Map.of("Species", "Human", "Role", "General")),
                new StarWarsCharacter("Han Solo", Map.of("Species", "Human", "Role", "Smuggler")),
                new StarWarsCharacter("Darth Vader", Map.of("Species", "Human", "Role", "Sith Lord")),
                new StarWarsCharacter("Yoda", Map.of("Species", "Unknown", "Role", "Jedi Master"))
        );
    }
}
