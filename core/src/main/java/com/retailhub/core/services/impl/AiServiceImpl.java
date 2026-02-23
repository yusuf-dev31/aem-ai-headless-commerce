package com.retailhub.core.services.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.apache.sling.commons.json.JSONArray;
import org.apache.sling.commons.json.JSONObject;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.retailhub.core.config.AiServiceConfig;
import com.retailhub.core.services.AiService;

@Component(service = AiService.class)
@Designate(ocd = AiServiceConfig.class)
public class AiServiceImpl implements AiService {

    private static final Logger LOG = LoggerFactory.getLogger(AiServiceImpl.class);

    private static final int DEFAULT_TIMEOUT_MS = 15000;
    private static final int MAX_DESCRIPTION_CHARS = 280;

    private volatile String apiEndpoint;
    private volatile String apiKey;
    private volatile int connectTimeoutMs = DEFAULT_TIMEOUT_MS;
    private volatile int requestTimeoutMs = DEFAULT_TIMEOUT_MS;
    private volatile int socketTimeoutMs = DEFAULT_TIMEOUT_MS;
    private volatile CloseableHttpClient httpClient;

    @Activate
    @Modified
    protected void activate(AiServiceConfig config) {
        this.apiEndpoint = config.apiEndpoint();
        this.apiKey = config.apiKey();
        this.connectTimeoutMs = Math.max(0, config.connectTimeoutMs());
        this.requestTimeoutMs = Math.max(0, config.requestTimeoutMs());
        this.socketTimeoutMs = Math.max(0, config.socketTimeoutMs());

        LOG.info("AI service configured. endpoint={}, apiKeyLast4={}, timeouts(ms)=[connect={},request={},socket={}]",
                apiEndpoint,
                maskKey(apiKey),
                connectTimeoutMs,
                requestTimeoutMs,
                socketTimeoutMs);

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(connectTimeoutMs)
                .setConnectionRequestTimeout(requestTimeoutMs)
                .setSocketTimeout(socketTimeoutMs)
                .build();

        this.httpClient = HttpClientBuilder.create()
                .useSystemProperties()
                .setDefaultRequestConfig(requestConfig)
                .build();
    }

    @Deactivate
    protected void deactivate() {
        if (httpClient == null) {
            return;
        }

        try {
            httpClient.close();
        } catch (IOException e) {
            LOG.debug("Failed to close HTTP client", e);
        }
    }

    @Override
    public String generateDescription(String productName) {
        return generateDescription(productName, null);
    }

    @Override
    public String generateDescription(String productName, String promptOverride) {
        String safeName = productName == null ? "" : productName.trim();
        if (safeName.isEmpty()) {
            return fallbackDescription("product");
        }

        if (apiEndpoint == null || apiEndpoint.trim().isEmpty() || apiKey == null || apiKey.trim().isEmpty()) {
            LOG.warn("AI API configuration missing or empty");
            return fallbackDescription(safeName);
        }

        if (httpClient == null) {
            LOG.warn("HTTP client is not initialized");
            return fallbackDescription(safeName);
        }

        String prompt = buildPrompt(safeName, promptOverride);
        String requestUrl = buildRequestUrl(apiEndpoint, apiKey);
        if (requestUrl == null) {
            LOG.warn("AI API request URL could not be built");
            return fallbackDescription(safeName);
        }

        try {
            HttpPost post = new HttpPost(requestUrl);
            post.setHeader("Content-Type", "application/json");
            post.setHeader("Accept", "application/json");

            JSONObject part = new JSONObject();
            part.put("text", prompt);
            JSONArray parts = new JSONArray();
            parts.put(part);
            JSONObject content = new JSONObject();
            content.put("parts", parts);
            JSONArray contents = new JSONArray();
            contents.put(content);
            JSONObject requestBody = new JSONObject();
            requestBody.put("contents", contents);

            post.setEntity(new StringEntity(requestBody.toString(), StandardCharsets.UTF_8));

            try (CloseableHttpResponse response = httpClient.execute(post)) {
                int status = response.getStatusLine().getStatusCode();
                String body = response.getEntity() != null
                        ? EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8)
                        : "";

                if (status != 200) {
                    LOG.warn("AI API call failed status={} endpoint={} body={}", status, apiEndpoint, body);
                    return fallbackDescription(safeName);
                }

                String description = sanitizeDescription(extractDescription(body));
                if (description.isEmpty()) {
                    LOG.warn("AI API returned empty description body={}", body);
                    return fallbackDescription(safeName);
                }

                return description;
            }
        } catch (Exception e) {
            LOG.error("AI API call failed: {}", e.toString(), e);
            return fallbackDescription(safeName);
        }
    }

    private String buildRequestUrl(String endpoint, String key) {
        String trimmed = endpoint == null ? "" : endpoint.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        if (trimmed.contains("key=")) {
            return trimmed;
        }

        return trimmed + (trimmed.contains("?") ? "&" : "?") + "key=" + key;
    }

    private String maskKey(String key) {
        if (key == null || key.length() < 4) {
            return "";
        }

        return key.substring(key.length() - 4);
    }

    private String extractDescription(String responseBody) {
        try {
            JSONObject json = new JSONObject(responseBody);
            JSONArray candidates = json.optJSONArray("candidates");
            if (candidates == null || candidates.length() == 0) {
                return "";
            }

            JSONObject candidate = candidates.optJSONObject(0);
            if (candidate == null) {
                return "";
            }

            JSONObject content = candidate.optJSONObject("content");
            JSONArray parts = content != null ? content.optJSONArray("parts") : null;
            JSONObject part = parts != null ? parts.optJSONObject(0) : null;
            return part != null ? part.optString("text", "") : "";
        } catch (Exception e) {
            LOG.debug("Failed to parse AI API response", e);
            return "";
        }
    }

    private String fallbackDescription(String productName) {
        return "AI description not available for " + productName;
    }

    private String sanitizeDescription(String description) {
        if (description == null) {
            return "";
        }

        String sanitized = description.replaceAll("[\r\n]+", " ")
                .replaceAll("\\s+", " ")
                .replace("**", "")
                .replace("*", "")
                .replace(">", "")
                .trim();

        if (sanitized.length() <= MAX_DESCRIPTION_CHARS) {
            return sanitized;
        }

        return sanitized.substring(0, MAX_DESCRIPTION_CHARS).trim();
    }

    private String buildPrompt(String productName, String promptOverride) {
        String base = "Write a single, plain-text product description for " + productName
                + ". Keep it 1-2 sentences and under 280 characters. No lists, no markdown.";

        if (promptOverride == null) {
            return base;
        }

        String trimmed = promptOverride.trim();
        if (trimmed.isEmpty()) {
            return base;
        }

        String cleaned = trimmed.replaceAll("[\r\n]+", " ").replaceAll("\\s+", " ").trim();
        if (cleaned.length() > 400) {
            cleaned = cleaned.substring(0, 400).trim();
        }

        return cleaned + " " + base;
    }
}
