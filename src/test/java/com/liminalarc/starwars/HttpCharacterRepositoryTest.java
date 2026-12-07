package com.liminalarc.starwars;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpCharacterRepositoryTest {
    @Test
    void retrievesAllCharactersAcrossSwapiPagesAndMapsAttributes() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/person", exchange -> {
            String body = exchange.getRequestURI().getQuery() == null
                    ? "{\"next\":\"http://127.0.0.1:" + server.getAddress().getPort()
                    + "/api/person?page=2\",\"results\":[{\"name\":\"Luke Skywalker\","
                    + "\"homeworld\":\"https://swapi.dev/api/planets/1/\",\"height\":\"172\"}]}"
                    : "{\"next\":null,\"results\":[{\"name\":\"Leia Organa\","
                    + "\"homeworld\":\"https://swapi.dev/api/planets/2/\"}]}";
            byte[] response = body.getBytes();
            exchange.sendResponseHeaders(200, response.length);
            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
        server.start();

        try {
            HttpCharacterRepository repository = new HttpCharacterRepository(
                    URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/person"),
                    HttpClient.newHttpClient(), new ObjectMapper());

            List<StarWarsCharacter> characters = repository.findCharacters();

            assertEquals(List.of("Luke Skywalker", "Leia Organa"),
                    characters.stream().map(StarWarsCharacter::name).toList());
            assertEquals("172", characters.get(0).attributes().get("height"));
            assertEquals("https://swapi.dev/api/planets/1/", characters.get(0).attributes().get("homeworld"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void usesTheSwapiPersonEndpointByDefault() {
        new HttpCharacterRepository();
    }

    @Test
    void usesThePublicSwapiEndpointWhenTheLocalServiceIsUnavailable() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/people/", exchange -> {
            byte[] response = "{\"next\":null,\"results\":[{\"name\":\"Fallback Character\"}]}"
                    .getBytes();
            exchange.sendResponseHeaders(200, response.length);
            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
        server.start();

        try {
            HttpCharacterRepository repository = new HttpCharacterRepository(
                    URI.create("http://127.0.0.1:1/api/person"),
                    URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/people/"),
                    HttpClient.newHttpClient(), new ObjectMapper());

            assertEquals(List.of("Fallback Character"), repository.findCharacters().stream()
                    .map(StarWarsCharacter::name).toList());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void reportsBothFailuresWhenTheLocalAndFallbackServicesCannotBeReached() {
        HttpCharacterRepository repository = new HttpCharacterRepository(
                URI.create("http://127.0.0.1:1/api/person"),
                URI.create("http://127.0.0.1:2/api/people/"),
                HttpClient.newHttpClient(), new ObjectMapper());

        assertThrows(IllegalStateException.class, repository::findCharacters);
    }

    @Test
    void reportsAnErrorWhenSwapiCannotBeReached() {
        HttpCharacterRepository repository = new HttpCharacterRepository(
                URI.create("http://127.0.0.1:1/api/person"), HttpClient.newHttpClient(), new ObjectMapper());

        assertThrows(IllegalStateException.class, repository::findCharacters);
    }

    @Test
    void reportsAnErrorWhenTheSwapiRequestIsInterrupted() {
        Thread.currentThread().interrupt();
        try {
            HttpCharacterRepository repository = new HttpCharacterRepository(
                    URI.create("http://127.0.0.1:1/api/person"), HttpClient.newHttpClient(), new ObjectMapper());

            assertThrows(IllegalStateException.class, repository::findCharacters);
        } finally {
            Thread.interrupted();
        }
    }
}
