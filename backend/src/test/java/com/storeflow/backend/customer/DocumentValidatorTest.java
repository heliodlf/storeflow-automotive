
package com.storeflow.backend.customer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentValidatorTest {


    @Test
    void shouldAcceptValidCpf() {

        boolean result = DocumentValidator.isValid(
                "529.982.247-25",
                "PF"
        );

        assertTrue(result);
    }

    @Test
    void shouldRejectInvalidCpf() {

        boolean result = DocumentValidator.isValid(
                "111.111.111-11",
                "PF"
        );

        assertFalse(result);
    }


    @Test
    void shouldAcceptValidNumericCnpj() {

        boolean result = DocumentValidator.isValid(
                "11.222.333/0001-81",
                "PJ"
        );

        assertTrue(result);
    }

    @Test
    void shouldRejectInvalidNumericCnpj() {

        boolean result = DocumentValidator.isValid(
                "11.222.333/0001-80",
                "PJ"
        );

        assertFalse(result);
    }

    @Test
    void shouldAcceptValidAlphanumericCnpjFormat() {

        boolean result = DocumentValidator.isValid(
                "12.ABC.345/01DE-35",
                "PJ"
        );

        assertTrue(result);
    }

    @Test
    void shouldRejectInvalidAlphanumericCnpjFormat() {

        boolean result = DocumentValidator.isValid(
                "12.ABC.345/01DE-3X",
                "PJ"
        );

        assertFalse(result);
    }

    @Test
    void shouldNormalizeNumericCnpj() {

        String result = DocumentValidator.normalize(
                "11.222.333/0001-81"
        );

        assertEquals("11222333000181", result);
    }

    @Test
    void shouldNormalizeAlphanumericCnpj() {

        String result = DocumentValidator.normalize(
                "12.abc.345/01de-35"
        );

        assertEquals("12ABC34501DE35", result);
    }

    @Test
    void shouldReturnNullWhenDocumentIsNull() {

        String result = DocumentValidator.normalize(null);

        assertNull(result);
    }

    @Test
    void shouldRejectNullDocument() {

        boolean result = DocumentValidator.isValid(null, "PF");

        assertFalse(result);
    }

    @Test
    void shouldRejectNullPersonType() {

        boolean result = DocumentValidator.isValid(
                "529.982.247-25",
                null
        );

        assertFalse(result);
    }

    @Test
    void shouldRejectInvalidPersonType() {

        boolean result = DocumentValidator.isValid(
                "529.982.247-25",
                "XX"
        );

        assertFalse(result);
    }

    @Test
    void shouldRejectInvalidDocumentFormat() {

        boolean result = DocumentValidator.isValid(
                "ABC123",
                "PJ"
        );

        assertFalse(result);
    }
}
