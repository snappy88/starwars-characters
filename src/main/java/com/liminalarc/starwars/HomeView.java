package com.liminalarc.starwars;

import java.util.List;

public interface HomeView {
    void displayCharacters(List<StarWarsCharacter> characters);

    void displayError(String message);
}
