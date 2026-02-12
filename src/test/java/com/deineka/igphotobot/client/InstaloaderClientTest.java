package com.deineka.igphotobot.client;

import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.util.UriComponentsBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstaRestClientTest {
    private static final String EXAMPLE_USER = "exampleUser";
    private final OkHttpClient mockClient = mock(OkHttpClient.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "https://example.com";
    private final InstaRestClient instaRestClient = new InstaRestClient(mockClient, objectMapper, baseUrl);

    @Test
    void testGetImageUrlsReturnsUrlsOnSuccessfulResponse() {
        String responseJson = "[\"https://example.com/image1.jpg\", \"https://example.com/image2.jpg\"]";
        setupMockResponse(200, responseJson);

        // Act
        Optional<List<String>> actualUrls = instaRestClient.getImageUrls(EXAMPLE_USER);

        // Assert
        assertTrue(actualUrls.isPresent());
        assertEquals(2, actualUrls.get().size());
        assertEquals("https://example.com/image1.jpg", actualUrls.get().get(0));
        assertEquals("https://example.com/image2.jpg", actualUrls.get().get(1));
        verify(mockClient, times(1)).newCall(any(Request.class));
    }

    @Test
    void testGetImageUrlsReturnsEmptyOnUnsuccessfulResponse() {
        setupMockResponse(404, "");

        // Act
        Optional<List<String>> actualUrls = instaRestClient.getImageUrls(EXAMPLE_USER);

        // Assert
        assertTrue(actualUrls.isEmpty());
        verify(mockClient, times(1)).newCall(any(Request.class));
    }

    @Test
    void testGetImageUrlsReturnsEmptyWhenResponseBodyIsNull() {
        setupMockResponse(200, null);

        // Act
        Optional<List<String>> actualUrls = instaRestClient.getImageUrls(EXAMPLE_USER);

        // Assert
        assertTrue(actualUrls.isEmpty());
        verify(mockClient, times(1)).newCall(any(Request.class));
    }

    private void setupMockResponse(int code, String body) {
        String requestUrl = UriComponentsBuilder.fromUriString(baseUrl)
                .buildAndExpand(EXAMPLE_USER)
                .toUriString();

        ResponseBody responseBody = body != null ? ResponseBody.create(body, null) : null;

        Response mockResponse = new Response.Builder()
                .request(new Request.Builder().url(requestUrl).build())
                .protocol(Protocol.HTTP_2)
                .code(code)
                .message("")
                .body(responseBody)
                .build();

        okhttp3.Call mockCall = mock(okhttp3.Call.class);
        try {
            when(mockCall.execute()).thenReturn(mockResponse);
        } catch (IOException e) {
            throw new RuntimeException("Mocking failed", e);
        }
        when(mockClient.newCall(any(Request.class))).thenReturn(mockCall);
    }
}