package com.liminalarc.starwars;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class HomeController {
    private final CharacterService characterService;
    private final HomeView view;

    public void navigateHome() {
        CharacterListResult result = characterService.loadCharacters();
        view.displayCharacters(result.characters());
        if (result.error()) {
            view.displayError("An error has occurred");
        }
    }
}
