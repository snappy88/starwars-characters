package com.liminalarc.starwars;

import java.util.ArrayList;
import java.util.List;

public final class CharacterCardContent {
    private CharacterCardContent() {
    }

    public static List<String> textFor(StarWarsCharacter character) {
        List<String> text = new ArrayList<>();
        text.add(character.name());
        character.attributes().forEach((name, value) -> text.add(name + ": " + value));
        return List.copyOf(text);
    }
}
