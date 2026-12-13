package com.gestion.service;

import com.gestion.util.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationTest {
    @Test
    void acceptsTrimmedRequiredTextWithinLength() {
        assertEquals("Ada", Validation.requiredText(" Ada ", "firstname", 100));
    }

    @Test
    void rejectsBlankOrOverlongRequiredText() {
        assertThrows(ApiException.class, () -> Validation.requiredText("  ", "name", 150));
        assertThrows(ApiException.class, () -> Validation.requiredText("x".repeat(151), "name", 150));
    }

    @Test
    void validatesNonNegativeAmountsAndPrecision() {
        assertEquals(new BigDecimal("99.90"), Validation.nonNegativeAmount(new BigDecimal("99.90"), "price"));
        assertThrows(ApiException.class, () -> Validation.nonNegativeAmount(new BigDecimal("-0.01"), "price"));
        assertThrows(ApiException.class, () -> Validation.nonNegativeAmount(new BigDecimal("1.001"), "price"));
        assertThrows(ApiException.class, () -> Validation.nonNegativeAmount(new BigDecimal("100000000"), "price"));
    }

    @Test
    void validatesPositiveIdentifiers() {
        assertEquals(7, Validation.positiveId(7L, "clientId"));
        assertThrows(ApiException.class, () -> Validation.positiveId(null, "clientId"));
        assertThrows(ApiException.class, () -> Validation.positiveId(0L, "clientId"));
    }
}