package com.gestion.controller;

import com.gestion.util.ApiException;
import com.sun.net.httpserver.HttpExchange;

import java.util.Arrays;

final class ControllerSupport {
    private ControllerSupport() {
    }

    static void requireMethod(HttpExchange exchange, String... allowedMethods) {
        String method = exchange.getRequestMethod().toUpperCase();
        if (Arrays.stream(allowedMethods).noneMatch(method::equals)) {
            exchange.getResponseHeaders().set("Allow", String.join(", ", allowedMethods));
            throw new ApiException(405, "Méthode HTTP non autorisée pour cette ressource.");
        }
    }
}