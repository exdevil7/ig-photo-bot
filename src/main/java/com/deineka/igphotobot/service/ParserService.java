package com.deineka.igphotobot.service;

import com.deineka.igphotobot.client.InstaRestClient;

import com.deineka.igphotobot.service.util.ImageUtils;

import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

@Service
public class ParserService {

    private final InstaRestClient instaRestClient;

    public ParserService(InstaRestClient instaRestClient) {
        this.instaRestClient = instaRestClient;
    }

    public List<ByteArrayInputStream> getInstaImages(String username) {
        return processImages(getInstaImageUrls(username));
    }

    private List<ByteArrayInputStream> processImages(List<String> urls) {
        return Optional.ofNullable(urls)
                .map(this::downloadImages)
                .orElseGet(Collections::emptyList)
                .parallelStream()
                .map(ImageUtils::reformatForIphone)
                .map(ByteArrayInputStream::new)
                .toList();
    }

    private List<byte[]> downloadImages(List<String> urls) {
        List<byte[]> results = Collections.synchronizedList(new ArrayList<>(urls.size()));
        Semaphore semaphore = new Semaphore(20);

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String url : urls) {
                executor.submit(() -> {
                    try {
                        semaphore.acquire();
                        try {
                            instaRestClient.downloadImage(url).ifPresent(results::add);
                        } finally {
                            semaphore.release();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        }

        return results;
    }

    private List<String> getInstaImageUrls(String username) {
        return instaRestClient.getImageUrls(username)
                .map(urls -> urls.stream()
                        .filter(url -> !url.isBlank())
                        .toList())
                .orElseGet(Collections::emptyList);
    }
}
