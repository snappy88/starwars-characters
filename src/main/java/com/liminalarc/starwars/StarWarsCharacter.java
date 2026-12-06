package com.liminalarc.starwars;

import java.util.Map;

public record StarWarsCharacter(String name, Map<String, String> attributes) {
    public StarWarsCharacter {
        attributes = Map.copyOf(attributes);
    }
}
