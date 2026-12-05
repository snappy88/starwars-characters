package com.liminalarc.starwars;

import java.util.List;

public record CharacterListResult(List<String> names, boolean error) {
    public CharacterListResult {
        names = List.copyOf(names);
    }

    public static CharacterListResult success(List<String> names) {
        return new CharacterListResult(names, false);
    }

    public static CharacterListResult failure() {
        return new CharacterListResult(List.of(), true);
    }
}
