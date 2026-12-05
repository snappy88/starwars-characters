package com.liminalarc.starwars;

public final class HomeController {
    private final CharacterService characterService;
    private final HomeView view;

    public HomeController(CharacterService characterService, HomeView view) {
        this.characterService = characterService;
        this.view = view;
    }

    public void navigateHome() {
        CharacterListResult result = characterService.loadCharacterNames();
        view.displayCharacterNames(result.names());
        if (result.error()) {
            view.displayError("An error has occurred");
        }
    }
}
