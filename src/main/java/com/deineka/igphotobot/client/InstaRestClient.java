package com.deineka.igphotobot.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class InstaRestClient {
    private static final Logger LOG = LoggerFactory.getLogger(InstaRestClient.class);

    private static final List<String> USER_AGENTS = List.of(
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Mozilla/5.0 (X11; Linux x86_64; rv:122.0) Gecko/20100101 Firefox/122.0",
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_2_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Mobile/15E148 Safari/604.1");

    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public InstaRestClient(OkHttpClient client, ObjectMapper objectMapper,
            @Value("${instaloader.base-url}") String baseUrl) {
        this.client = client;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
    }

    public Optional<List<String>> getImageUrls(String username) {
        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .buildAndExpand(username)
                .toUriString();

        Request request = new Request.Builder()
                .url(url)
                .header(HttpHeaders.USER_AGENT, getRandomUserAgent())
                .build();

        LOG.info("Calling: {}", url);
        try (Response response = client.newCall(request).execute()) {
            LOG.info("Response: {}", response.code());
            if (!response.isSuccessful() || response.body() == null) {
                return Optional.empty();
            }
            List<String> urls = objectMapper.readValue(response.body().string(),
                    new TypeReference<>() {
                    });
            return Optional.of(urls);
        } catch (Exception e) {
            LOG.error("Failed to fetch image urls for {}", username, e);
            return Optional.empty();
        }
    }

    public Optional<byte[]> downloadImage(String url) {
        Request request = new Request.Builder()
                .url(url)
                .header(HttpHeaders.USER_AGENT, getRandomUserAgent())
                .header(HttpHeaders.ACCEPT, "image/*")
                .build();
        LOG.info("Downloading image from {}", url);
        try (Response response = client.newCall(request).execute()) {
            return Optional.ofNullable(response.body())
                    .filter(_ -> response.isSuccessful())
                    .map(body -> {
                        try {
                            return body.bytes();
                        } catch (Exception _) {
                            return null;
                        }
                    });
        } catch (Exception _) {
            LOG.warn("Failed to download image from {}", url);
            return Optional.empty();
        }
    }

    private String getRandomUserAgent() {
        return USER_AGENTS.get(ThreadLocalRandom.current().nextInt(USER_AGENTS.size()));
    }
}
