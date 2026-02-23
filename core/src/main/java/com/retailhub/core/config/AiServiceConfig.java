package com.retailhub.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "RetailHub AI Service Configuration",
        description = "Configuration for AI API integration"
)
public @interface AiServiceConfig {

    @AttributeDefinition(name = "API Endpoint")
    String apiEndpoint() default "https://api.example.com/generate";

    @AttributeDefinition(name = "API Key")
    String apiKey() default "";

    @AttributeDefinition(name = "Connect Timeout (ms)")
    int connectTimeoutMs() default 15000;

    @AttributeDefinition(name = "Request Timeout (ms)")
    int requestTimeoutMs() default 15000;

    @AttributeDefinition(name = "Socket Timeout (ms)")
    int socketTimeoutMs() default 15000;
}
