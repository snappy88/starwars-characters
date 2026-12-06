package com.liminalarc.starwars;

import java.util.List;
import java.util.function.Consumer;

public interface HomeView {
    void displayCharacters(List<StarWarsCharacter> characters);

    void displayError(String message);

    void setSearchAction(Consumer<String> searchAction);
}
