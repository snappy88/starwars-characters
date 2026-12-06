package com.liminalarc.starwars;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class HomeController {
    private final CharacterService characterService;
    private final AttributeInformationProvider informationProvider;
    private final HomeView view;

    public void navigateHome() {
        view.setSearchAction(this::searchCharacters);
        view.setAttributeSelectionAction(this::displayAttributeInformation);
        display(characterService.loadCharacters());
    }

    public void searchCharacters(String searchText) {
        display(characterService.searchCharacters(searchText));
    }

    public void displayAttributeInformation(CharacterAttribute attribute) {
        try {
            view.displayAttributeInformation(attribute.name(), informationProvider.getInformation(attribute.link()));
        } catch (RuntimeException exception) {
            view.displayError("An error has occurred");
        }
    }

    private void display(CharacterListResult result) {
        view.displayCharacters(result.characters());
        if (result.error()) {
            view.displayError("An error has occurred");
        }
    }
}
