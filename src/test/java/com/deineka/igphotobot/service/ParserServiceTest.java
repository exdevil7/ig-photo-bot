package com.deineka.igphotobot.service;

import com.deineka.igphotobot.client.InstaRestClient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParserServiceTest {

    public static final String MOCK_USER = "mockUser";
    public static final List<String> MOCK_URLS = List.of(
            "https://example.com/image1.jpg",
            "https://example.com/image2.webp");

    @Mock
    private InstaRestClient instaRestClient;

    @InjectMocks
    private ParserService parserService;

    @BeforeEach
    void setUp() {
        parserService = new ParserService(instaRestClient);
    }

    @Test
    void testGetInstaImages_withValidUsername_returnsImages() {
        // Arrange
        when(instaRestClient.getImageUrls(MOCK_USER)).thenReturn(Optional.of(MOCK_URLS));
        mockImageDownload(MOCK_URLS);

        // Act
        List<ByteArrayInputStream> resultImages = parserService.getInstaImages(MOCK_USER);

        // Asserta
        assertEquals(MOCK_URLS.size(), resultImages.size());
    }

    @Test
    void testGetInstaImages_withNoImages_returnsEmptyList() {
        // Arrange
        when(instaRestClient.getImageUrls(MOCK_USER)).thenReturn(Optional.empty());

        // Act
        List<ByteArrayInputStream> resultImages = parserService.getInstaImages(MOCK_USER);

        // Assert
        assertEquals(0, resultImages.size());
    }

    private void mockImageDownload(List<String> urls) {
        when(instaRestClient.downloadImage(anyString()))
                .thenAnswer(invocation -> {
                    String url = invocation.getArgument(0, String.class);
                    return urls.contains(url) ? Optional.of(url.getBytes()) : Optional.empty();
                });
    }
}