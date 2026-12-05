package com.liminalarc.starwars;

import java.util.List;

public interface HomeView {
    void displayCharacterNames(List<String> names);

    void displayError(String message);
}
