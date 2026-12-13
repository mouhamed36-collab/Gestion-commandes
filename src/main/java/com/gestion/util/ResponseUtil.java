package com.gestion.util;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public final class ResponseUtil {
    private ResponseUtil() {
    }

    public static void send(HttpExchange exchange, int statusCode, String message, Object data) throws IOException {
        byte[] body = JsonUtil.toBytes(new ApiResponse<>(statusCode < 400, message, data));
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(statusCode, body.length);
        exchange.getResponseBody().write(body);
    }

    public static void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
    }
}