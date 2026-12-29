package com.storeflow.backend.customer;

public class DocumentValidator {

    public static String normalize(String document) {

        if (document == null) {
            return null;
        }

        return document
                .replaceAll("[./\\-\\s]", "")
                .toUpperCase();
    }

    public static boolean isValid(String document, String personType) {

        if (document == null || personType == null) {
            return false;
        }

        String normalized = normalize(document);

        if (personType.equals("PF")) {
            return isValidCpf(normalized);
        }

        if (personType.equals("PJ")) {
            return isValidCnpj(normalized);
        }

        return false;
    }

    private static boolean isValidCpf(String cpf) {

        if (!cpf.matches("[0-9]{11}")
                || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        int sum = 0;

        for (int i = 0; i < 9; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }

        int firstDigit = 11 - (sum % 11);

        if (firstDigit >= 10) {
            firstDigit = 0;
        }

        if (firstDigit != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }

        sum = 0;

        for (int i = 0; i < 10; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }

        int secondDigit = 11 - (sum % 11);

        if (secondDigit >= 10) {
            secondDigit = 0;
        }

        return secondDigit == Character.getNumericValue(cpf.charAt(10));
    }

    private static boolean isValidCnpj(String cnpj) {

        if (!cnpj.matches("[A-Z0-9]{12}[0-9]{2}")) {
            return false;
        }

        int[] firstWeights = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int firstDigit = calculateDigit(
                cnpj.substring(0, 12),
                firstWeights
        );

        if (firstDigit != Character.getNumericValue(cnpj.charAt(12))) {
            return false;
        }

        int[] secondWeights = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int secondDigit = calculateDigit(
                cnpj.substring(0, 13),
                secondWeights
        );

        return secondDigit == Character.getNumericValue(cnpj.charAt(13));
    }

    private static int calculateDigit(String document, int[] weights) {

        int sum = 0;

        for (int i = 0; i < weights.length; i++) {
            int value = document.charAt(i) - '0';
            sum += value * weights[i];
        }

        int remainder = sum % 11;

        return remainder < 2 ? 0 : 11 - remainder;
    }
}