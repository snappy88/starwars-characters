package com.liminalarc.starwars;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HomeSteps {
    private CharacterRepository repository;
    private RecordingView view;

    @Before
    public void setUp() {
        view = new RecordingView();
    }

    @Given("a list of characters")
    public void aListOfCharacters() {
        repository = () -> List.of("Luke Skywalker", "Leia Organa");
    }

    @Given("an empty list of characters")
    public void anEmptyListOfCharacters() {
        repository = List::of;
    }

    @Given("an exception when accessing a list of characters")
    public void anExceptionWhenAccessingAListOfCharacters() {
        repository = () -> { throw new IllegalStateException("data source unavailable"); };
    }

    @When("I navigate to the home page")
    public void iNavigateToTheHomePage() {
        new HomeController(new CharacterService(repository), view).navigateHome();
    }

    @Then("a list of character names should display")
    public void aListOfCharacterNamesShouldDisplay() {
        assertEquals(List.of("Luke Skywalker", "Leia Organa"), view.names);
    }

    @Then("the list is empty")
    public void theListIsEmpty() {
        assertTrue(view.names.isEmpty());
    }

    @Then("a notification {string} should be displayed")
    public void aNotificationShouldBeDisplayed(String message) {
        assertFalse(view.messages.isEmpty());
        assertEquals(message, view.messages.get(0));
    }

    private static final class RecordingView implements HomeView {
        private List<String> names = List.of();
        private List<String> messages = List.of();

        @Override
        public void displayCharacterNames(List<String> names) {
            this.names = List.copyOf(names);
        }

        @Override
        public void displayError(String message) {
            messages = List.of(message);
        }
    }
}
