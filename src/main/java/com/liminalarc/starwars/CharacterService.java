package com.liminalarc.starwars;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class CharacterService {
    private final CharacterRepository repository;

    public CharacterListResult loadCharacters() {
        try {
            List<StarWarsCharacter> characters = repository.findCharacters();
            return CharacterListResult.success(characters);
        } catch (RuntimeException exception) {
            return CharacterListResult.failure();
        }
    }
}
