package com.storeflow.backend.supplier;

import java.time.OffsetDateTime;

public record SupplierResponse(
        Long id,
        String personType,
        String name,
        String tradeName,
        String document,
        String email,
        String phone,
        String mobilePhone,
        String zipCode,
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        Boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}