package com.liminalarc.starwars;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpAttributeInformationProviderTest {
    @Test
    void returnsInformationFromTheAttributeLink() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/homeworld", exchange -> {
            byte[] response = "{\"name\":\"Tatooine\"}".getBytes();
            exchange.sendResponseHeaders(200, response.length);
            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
        server.start();

        try {
            String link = "http://127.0.0.1:" + server.getAddress().getPort() + "/homeworld";
            assertEquals("{\"name\":\"Tatooine\"}",
                    new HttpAttributeInformationProvider().getInformation(link));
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
