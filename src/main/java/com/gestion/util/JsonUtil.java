package com.gestion.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public final class JsonUtil {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private JsonUtil() {
    }

    public static <T> T read(HttpExchange exchange, Class<T> type) {
        try {
            return OBJECT_MAPPER.readValue(exchange.getRequestBody(), type);
        } catch (IOException | RuntimeException exception) {
            throw ApiException.badRequest("Le corps JSON est invalide ou incomplet.");
        }
    }

    public static byte[] toBytes(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsBytes(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de générer la réponse JSON.", exception);
        }
    }
}