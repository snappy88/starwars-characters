package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomeControllerTest {
    @Test
    void displaysCharactersWithoutAnErrorForSuccessfulLoading() {
        StarWarsCharacter character = new StarWarsCharacter("Leia Organa", Map.of("Role", "General"));
        RecordingView view = new RecordingView();

        new HomeController(new CharacterService(() -> List.of(character)), link -> List.of(), view).navigateHome();

        assertEquals(List.of(character), view.characters);
        assertTrue(view.errors.isEmpty());
    }

    @Test
    void displaysAnEmptyListAndNotificationWhenLoadingFails() {
        RecordingView view = new RecordingView();

        new HomeController(new CharacterService(() -> {
            throw new IllegalStateException("unavailable");
        }), link -> List.of(), view).navigateHome();

        assertTrue(view.characters.isEmpty());
        assertEquals(List.of("An error has occurred"), view.errors);
    }

    @Test
    void filtersDisplayedCharactersWhenTheViewInvokesSearch() {
        StarWarsCharacter luke = new StarWarsCharacter("Luke Skywalker", Map.of());
        StarWarsCharacter leia = new StarWarsCharacter("Leia Organa", Map.of());
        RecordingView view = new RecordingView();
        HomeController controller = new HomeController(
                new CharacterService(() -> List.of(luke, leia)), link -> List.of(), view);

        controller.navigateHome();
        view.searchAction.accept("leia");

        assertEquals(List.of(leia), view.characters);
    }

    @Test
    void displaysInformationWhenACharacterAttributeIsSelected() {
        RecordingView view = new RecordingView();
        List<AttributeField> fields = List.of(new AttributeField("Name", "Tatooine"));
        HomeController controller = new HomeController(
                new CharacterService(List::of), link -> fields, view);

        controller.navigateHome();
        view.attributeSelectionAction.accept(new CharacterAttribute("Homeworld", "https://example.test/tatooine"));

        assertEquals("Homeworld", view.informationName);
        assertEquals(fields, view.information);
    }

    @Test
    void displaysAnErrorWhenAttributeInformationCannotBeLoaded() {
        RecordingView view = new RecordingView();
        HomeController controller = new HomeController(
                new CharacterService(List::of), link -> { throw new IllegalStateException("unavailable"); }, view);

        controller.navigateHome();
        view.attributeSelectionAction.accept(new CharacterAttribute("Homeworld", "https://example.test/tatooine"));

        assertEquals(List.of("An error has occurred"), view.errors);
    }

    private static final class RecordingView implements HomeView {
        private List<StarWarsCharacter> characters = List.of();
        private List<String> errors = List.of();
        private Consumer<String> searchAction = ignored -> { };
        private Consumer<CharacterAttribute> attributeSelectionAction = ignored -> { };
        private String informationName;
        private List<AttributeField> information;

        @Override
        public void displayCharacters(List<StarWarsCharacter> characters) {
            this.characters = List.copyOf(characters);
        }

        @Override
        public void displayError(String message) {
            errors = List.of(message);
        }

        @Override
        public void setSearchAction(Consumer<String> searchAction) {
            this.searchAction = searchAction;
        }

        @Override
        public void setAttributeSelectionAction(Consumer<CharacterAttribute> attributeSelectionAction) {
            this.attributeSelectionAction = attributeSelectionAction;
        }

        @Override
        public void displayAttributeInformation(String attributeName, List<AttributeField> information) {
            this.informationName = attributeName;
            this.information = information;
        }
    }
}
