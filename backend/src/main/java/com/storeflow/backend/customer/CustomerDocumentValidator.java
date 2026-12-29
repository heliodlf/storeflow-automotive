package com.storeflow.backend.customer;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CustomerDocumentValidator
        implements ConstraintValidator<ValidCustomerDocument, CustomerRequest> {

    @Override
    public boolean isValid(
            CustomerRequest request,
            ConstraintValidatorContext context
    ) {

        if (request == null) {
            return true;
        }

        String document = request.getDocument();

        // Documento continua opcional.
        if (document == null || document.isBlank()) {
            return true;
        }

        return DocumentValidator.isValid(
                document,
                request.getPersonType()
        );
    }
}