package com.storeflow.backend.supplier;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SupplierRequest(

        @NotBlank(message = "O tipo de pessoa e obrigatorio.")
        @Pattern(regexp = "PF|PJ", message = "O tipo de pessoa deve ser PF ou PJ.")
        String personType,

        @NotBlank(message = "O nome e obrigatorio.")
        @Size(max = 150, message = "O nome deve ter no maximo 150 caracteres.")
        String name,

        @Size(max = 150, message = "O nome fantasia deve ter no maximo 150 caracteres.")
        String tradeName,

        @Size(max = 18, message = "O documento deve ter no maximo 18 caracteres.")
        String document,

        @Email(message = "O email informado e invalido.")
        @Size(max = 180, message = "O email deve ter no maximo 180 caracteres.")
        String email,

        @Size(max = 20)
        String phone,

        @Size(max = 20)
        String mobilePhone,

        @Size(max = 9)
        String zipCode,

        @Size(max = 150)
        String street,

        @Size(max = 20)
        String number,

        @Size(max = 100)
        String complement,

        @Size(max = 100)
        String neighborhood,

        @Size(max = 100)
        String city,

        @Pattern(regexp = "^[A-Za-z]{2}$", message = "O estado deve conter duas letras.")
        String state
) {
}