package com.liminalarc.starwars;

import java.util.List;

public final class CharacterService {
    private final CharacterRepository repository;

    public CharacterService(CharacterRepository repository) {
        this.repository = repository;
    }

    public CharacterListResult loadCharacterNames() {
        try {
            List<String> names = repository.findCharacterNames();
            return CharacterListResult.success(names);
        } catch (RuntimeException exception) {
            return CharacterListResult.failure();
        }
    }
}
