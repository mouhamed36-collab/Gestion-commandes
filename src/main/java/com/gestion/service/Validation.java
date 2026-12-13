package com.gestion.service;

import com.gestion.util.ApiException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

final class Validation {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

    private Validation() {
    }

    static String requiredText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw ApiException.badRequest("Le champ « " + field + " » est obligatoire.");
        }
        String normalized = value.trim();
        if (normalized.length() > maxLength) {
            throw ApiException.badRequest("Le champ « " + field + " » dépasse " + maxLength + " caractères.");
        }
        return normalized;
    }

    static String email(String value) {
        String email = requiredText(value, "email", 150);
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw ApiException.badRequest("L’adresse email est invalide.");
        }
        return email;
    }

    static BigDecimal nonNegativeAmount(BigDecimal amount, String field) {
        if (amount == null || amount.signum() < 0 || amount.compareTo(MAX_AMOUNT) > 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw ApiException.badRequest("Le champ « " + field + " » doit être compris entre 0 et 99999999.99, avec au plus deux décimales.");
        }
        return amount;
    }

    static long positiveId(Long id, String field) {
        if (id == null || id <= 0) {
            throw ApiException.badRequest("L’identifiant « " + field + " » doit être un entier positif.");
        }
        return id;
    }
}