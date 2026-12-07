package com.liminalarc.starwars;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpAttributeInformationProviderTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            {"name":"Tatooine","surface_water":1}|Name: Tatooine;Surface water: 1
            {"status":"ok","data":{"name":"Tatooine","url":"https://example.test/planet","climate":["arid","dry"],"details":{"terrain":"desert","url":"https://example.test/details"}}}|Name: Tatooine;Climate [1]: arid;Climate [2]: dry;Details / Terrain: desert
            {"data":"Tatooine"}|Value: Tatooine
            """)
    void returnsReadableFieldsFromTheAttributeData(String body, String expected) throws IOException {
        assertEquals(List.of(expected.split(";")), requestInformation(200, body).stream()
                .map(field -> field.label() + ": " + field.value())
                .toList());
    }

    @Test
    void doesNotDisplayAnHttpErrorAsAttributeInformation() {
        assertThrows(IllegalStateException.class,
                () -> requestInformation(404, "{\"detail\":\"Not found\"}"));
    }

    private List<AttributeField> requestInformation(int status, String body) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/homeworld", exchange -> {
            byte[] response = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, response.length);
            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
        server.start();

        try {
            String link = "http://127.0.0.1:" + server.getAddress().getPort() + "/homeworld";
            return new HttpAttributeInformationProvider().getInformation(link);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void reportsAnErrorWhenTheAttributeLinkCannotBeLoaded() {
        assertThrows(IllegalStateException.class,
                () -> new HttpAttributeInformationProvider().getInformation("http://127.0.0.1:1/unavailable"));
    }

    @Test
    void reportsAnErrorWhenTheRequestIsInterrupted() {
        Thread.currentThread().interrupt();
        try {
            assertThrows(IllegalStateException.class,
                    () -> new HttpAttributeInformationProvider().getInformation("http://127.0.0.1:1/unavailable"));
        } finally {
            Thread.interrupted();
        }
    }
}
