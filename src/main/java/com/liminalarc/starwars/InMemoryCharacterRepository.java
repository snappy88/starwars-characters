package com.liminalarc.starwars;

import java.util.List;

public final class InMemoryCharacterRepository implements CharacterRepository {
    @Override
    public List<String> findCharacterNames() {
        return List.of(
                "Luke Skywalker",
                "Leia Organa",
                "Han Solo",
                "Darth Vader",
                "Yoda"
        );
    }
}
