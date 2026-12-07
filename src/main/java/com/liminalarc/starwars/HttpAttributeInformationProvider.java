package com.liminalarc.starwars;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class HttpAttributeInformationProvider implements AttributeInformationProvider {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<AttributeField> getInformation(String link) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(link))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new IllegalStateException("Unable to load attribute information (HTTP "
                        + response.statusCode() + ")");
            }
            JsonNode payload = objectMapper.readTree(response.body());
            JsonNode data = payload.path("data");
            List<AttributeField> fields = new ArrayList<>();
            appendFields(data.isMissingNode() ? payload : data, "", fields);
            return List.copyOf(fields);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load attribute information", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Unable to load attribute information", exception);
        }
    }

    private void appendFields(JsonNode value, String label, List<AttributeField> fields) {
        if (value.isObject()) {
            String prefix = label.isEmpty() ? "" : label + " / ";
            value.fields().forEachRemaining(field -> {
                if (field.getKey().equalsIgnoreCase("url")) {
                    return;
                }
                String name = field.getKey().replace('_', ' ');
                if (!name.isEmpty()) {
                    name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
                }
                appendFields(field.getValue(), prefix + name, fields);
            });
        } else if (value.isArray()) {
            for (int index = 0; index < value.size(); index++) {
                appendFields(value.get(index), label + " [" + (index + 1) + "]", fields);
            }
        } else {
            fields.add(new AttributeField(label.isEmpty() ? "Value" : label, value.asText()));
        }
    }
}
