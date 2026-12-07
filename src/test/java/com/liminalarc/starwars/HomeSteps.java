package com.liminalarc.starwars;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HomeSteps {
    private CharacterRepository repository;
    private RecordingView view;
    private String searchText;

    @Before
    public void setUp() {
        view = new RecordingView();
    }

    @Given("a list of characters")
    public void aListOfCharacters() {
        repository = () -> List.of(
                new StarWarsCharacter("Luke Skywalker", Map.of("Role", "Jedi")),
                new StarWarsCharacter("Leia Organa", Map.of()));
    }

    @Given("an empty list of characters")
    public void anEmptyListOfCharacters() {
        repository = List::of;
    }

    @Given("an exception when accessing a list of characters")
    public void anExceptionWhenAccessingAListOfCharacters() {
        repository = () -> { throw new IllegalStateException("data source unavailable"); };
    }

    @Given("a character")
    public void aCharacter() {
        repository = () -> List.of(new StarWarsCharacter("Luke Skywalker", Map.of()));
    }

    @Given("a character with link attributes")
    public void aCharacterWithLinkAttributes() {
        repository = () -> List.of(new StarWarsCharacter("Luke Skywalker", Map.of(
                "Homeworld", "https://example.test/tatooine",
                "Profile", "https://example.test/luke")));
    }

    @When("the character has attributes")
    public void theCharacterHasAttributes() {
        repository = () -> List.of(new StarWarsCharacter(
                "Luke Skywalker", Map.of("Species", "Human", "Role", "Jedi")));
        navigateHome();
    }

    @When("the character has no attributes")
    public void theCharacterHasNoAttributes() {
        navigateHome();
    }

    @When("the character is viewed")
    public void theCharacterIsViewed() {
        navigateHome();
    }

    @When("the character attribute is viewed")
    public void theCharacterAttributeIsViewed() {
        view.attributeSelectionAction.accept(new CharacterAttribute(
                "Homeworld", "https://example.test/tatooine"));
    }

    @When("I navigate to the home page")
    public void iNavigateToTheHomePage() {
        navigateHome();
    }

    @When("the user types {string} into the search box")
    public void theUserTypesIntoTheSearchBox(String text) {
        searchText = text;
    }

    @When("the user hits search or hits enter")
    public void theUserHitsSearchOrHitsEnter() {
        view.searchAction.accept(searchText);
    }

    @Then("the character list should contain only {string}")
    public void theCharacterListShouldContainOnly(String name) {
        assertEquals(List.of(name), view.characters.stream().map(StarWarsCharacter::name).toList());
    }

    private void navigateHome() {
        new HomeController(new CharacterService(repository),
                link -> List.of(new AttributeField("Name", "Tatooine")), view).navigateHome();
    }

    @Then("a list of character names should display")
    public void aListOfCharacterNamesShouldDisplay() {
        assertEquals(List.of("Luke Skywalker", "Leia Organa"), view.characters.stream()
                .map(StarWarsCharacter::name).toList());
    }

    @Then("the list is empty")
    public void theListIsEmpty() {
        assertTrue(view.characters.isEmpty());
    }

    @Then("a notification {string} should be displayed")
    public void aNotificationShouldBeDisplayed(String message) {
        assertFalse(view.messages.isEmpty());
        assertEquals(message, view.messages.get(0));
    }

    @Then("each attribute should be displayed as text")
    public void eachAttributeShouldBeDisplayedAsText() {
        assertTrue(view.cardTexts.get(0).contains("Species: Human"));
        assertTrue(view.cardTexts.get(0).contains("Role: Jedi"));
    }

    @Then("only the character's name should be displayed")
    public void onlyTheCharactersNameShouldBeDisplayed() {
        assertEquals(List.of(List.of("Luke Skywalker")), view.cardTexts);
    }

    @Then("all attributes that are links should display as card")
    public void allAttributesThatAreLinksShouldDisplayAsCard() {
        assertEquals(Set.of("Homeworld", "Profile"), Set.copyOf(view.linkCards));
    }

    @Then("the attribute card should display {string} with the value {string}")
    public void theAttributeInformationShouldBeDisplayed(String label, String value) {
        assertEquals(List.of(new AttributeField(label, value)), view.information);
    }

    private static final class RecordingView implements HomeView {
        private List<StarWarsCharacter> characters = List.of();
        private List<List<String>> cardTexts = List.of();
        private List<String> messages = List.of();
        private List<String> linkCards = List.of();
        private Consumer<String> searchAction = ignored -> { };
        private Consumer<CharacterAttribute> attributeSelectionAction = ignored -> { };
        private List<AttributeField> information;

        @Override
        public void displayCharacters(List<StarWarsCharacter> characters) {
            this.characters = List.copyOf(characters);
            cardTexts = characters.stream()
                    .map(character -> {
                        List<String> text = new java.util.ArrayList<>();
                        text.add(character.name());
                        character.attributes().forEach((name, value) -> text.add(name + ": " + value));
                        return List.copyOf(text);
                    })
                    .toList();
            linkCards = characters.stream()
                    .flatMap(character -> character.linkAttributes().stream())
                    .map(CharacterAttribute::name)
                    .toList();
        }

        @Override
        public void displayError(String message) {
            messages = List.of(message);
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
            this.information = information;
        }
    }
}
