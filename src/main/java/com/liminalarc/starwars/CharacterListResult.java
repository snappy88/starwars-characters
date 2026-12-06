package com.liminalarc.starwars;

import java.util.List;

public record CharacterListResult(List<StarWarsCharacter> characters, boolean error) {
    public CharacterListResult {
        characters = List.copyOf(characters);
    }

    public static CharacterListResult success(List<StarWarsCharacter> characters) {
        return new CharacterListResult(characters, false);
    }

    public static CharacterListResult failure() {
        return new CharacterListResult(List.of(), true);
    }
}
