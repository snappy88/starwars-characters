package com.liminalarc.starwars;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class HomeController {
    private final CharacterService characterService;
    private final HomeView view;

    public void navigateHome() {
        view.setSearchAction(this::searchCharacters);
        display(characterService.loadCharacters());
    }

    public void searchCharacters(String searchText) {
        display(characterService.searchCharacters(searchText));
    }

    private void display(CharacterListResult result) {
        view.displayCharacters(result.characters());
        if (result.error()) {
            view.displayError("An error has occurred");
        }
    }
}
