package com.retailhub.core.services;

public interface AiService {

    String generateDescription(String productName);

    default String generateDescription(String productName, String prompt) {
        return generateDescription(productName);
    }
}
