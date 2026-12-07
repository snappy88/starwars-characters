Feature: Display Star Wars characters

  Scenario: Display a list of character names
    Given a list of characters
    When I navigate to the home page
    Then a list of character names should display

  Scenario: Display an empty list
    Given an empty list of characters
    When I navigate to the home page
    Then the list is empty

  Scenario: Handle an exception while loading characters
    Given an exception when accessing a list of characters
    When I navigate to the home page
    Then the list is empty
    And a notification "An error has occurred" should be displayed

  Scenario: Display character attributes on cards
    Given a character
    When the character has attributes
    Then each attribute should be displayed as text

  Scenario: Display only a character name when no attributes exist
    Given a character
    When the character has no attributes
    Then only the character's name should be displayed

  Scenario: Filter characters from the search box
    Given a list of characters
    When I navigate to the home page
    And the user types "luke" into the search box
    And the user hits search or hits enter
    Then the character list should contain only "Luke Skywalker"

  Scenario: Display linked character attributes as cards
    Given a character with link attributes
    When the character is viewed
    Then all attributes that are links should display as card

  Scenario: Display information for a linked character attribute
    Given a character with link attributes
    When the character is viewed
    And the character attribute is viewed
    Then the attribute card should display "Name" with the value "Tatooine"
