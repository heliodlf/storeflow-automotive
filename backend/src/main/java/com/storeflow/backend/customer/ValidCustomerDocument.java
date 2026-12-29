package com.storeflow.backend.customer;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomerDocumentValidator.class)
public @interface ValidCustomerDocument {

    String message() default "O documento não corresponde ao tipo de pessoa informado";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}