package com.liminalarc.starwars;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HttpCharacterRepository implements CharacterRepository {
    private final HttpClient client;
    private final ObjectMapper objectMapper;
    private final URI firstPage;
    private final URI fallbackPage;

    public HttpCharacterRepository() {
        this(URI.create("http://swapi/api/person"),
                URI.create("https://swapi.dev/api/people/"), HttpClient.newHttpClient(), new ObjectMapper());
    }

    HttpCharacterRepository(URI firstPage, HttpClient client, ObjectMapper objectMapper) {
        this(firstPage, null, client, objectMapper);
    }

    HttpCharacterRepository(URI firstPage, URI fallbackPage, HttpClient client, ObjectMapper objectMapper) {
        this.firstPage = firstPage;
        this.fallbackPage = fallbackPage;
        this.client = client;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<StarWarsCharacter> findCharacters() {
        try {
            return loadAllPages(firstPage);
        } catch (IllegalStateException primaryFailure) {
            if (fallbackPage == null) {
                throw primaryFailure;
            }
            try {
                return loadAllPages(fallbackPage);
            } catch (IllegalStateException fallbackFailure) {
                primaryFailure.addSuppressed(fallbackFailure);
                throw primaryFailure;
            }
        }
    }

    private List<StarWarsCharacter> loadAllPages(URI firstPage) {
        List<StarWarsCharacter> characters = new ArrayList<>();
        URI page = firstPage;
        while (page != null) {
            PageResult result = getPage(page);
            characters.addAll(result.characters());
            page = result.nextPage();
        }
        return List.copyOf(characters);
    }

    private PageResult getPage(URI page) {
        HttpRequest request = HttpRequest.newBuilder(page).GET().build();
        try {
            String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
            JsonNode response = objectMapper.readTree(body);
            List<StarWarsCharacter> characters = new ArrayList<>();
            response.path("results").forEach(person -> characters.add(toCharacter(person)));
            JsonNode next = response.get("next");
            return new PageResult(characters, next == null || next.isNull() ? null : URI.create(next.asText()));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load characters from SWAPI", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Unable to load characters from SWAPI", exception);
        }
    }

    private StarWarsCharacter toCharacter(JsonNode person) {
        Map<String, String> attributes = new LinkedHashMap<>();
        person.fields().forEachRemaining(attribute -> {
            if (!attribute.getKey().equals("name") && attribute.getValue().isValueNode()) {
                attributes.put(attribute.getKey(), attribute.getValue().asText());
            }
        });
        return new StarWarsCharacter(person.path("name").asText(), attributes);
    }

    private record PageResult(List<StarWarsCharacter> characters, URI nextPage) {
    }
}
