package com.liminalarc.starwars;

import java.util.List;

public interface CharacterRepository {
    List<StarWarsCharacter> findCharacters();
}
