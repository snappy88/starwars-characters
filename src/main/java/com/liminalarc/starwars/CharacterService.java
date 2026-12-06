package com.liminalarc.starwars;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Locale;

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

    public CharacterListResult searchCharacters(String searchText) {
        CharacterListResult result = loadCharacters();
        if (result.error() || searchText == null || searchText.isBlank()) {
            return result;
        }

        String normalizedSearchText = searchText.toLowerCase(Locale.ROOT);
        List<StarWarsCharacter> matches = result.characters().stream()
                .filter(character -> character.name().toLowerCase(Locale.ROOT).contains(normalizedSearchText))
                .toList();
        return CharacterListResult.success(matches);
    }
}
