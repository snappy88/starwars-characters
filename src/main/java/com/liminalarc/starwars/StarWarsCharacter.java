package com.liminalarc.starwars;

import java.util.Map;
import java.util.List;

public record StarWarsCharacter(String name, Map<String, String> attributes) {
    public StarWarsCharacter {
        attributes = Map.copyOf(attributes);
    }

    public List<CharacterAttribute> linkAttributes() {
        return attributes.entrySet().stream()
                .filter(attribute -> attribute.getValue().startsWith("http://")
                        || attribute.getValue().startsWith("https://"))
                .map(attribute -> new CharacterAttribute(attribute.getKey(), attribute.getValue()))
                .toList();
    }
}
