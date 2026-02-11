package com.deineka.igphotobot.service;

import com.deineka.igphotobot.model.HistoryRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HistoryService {

    private final String historyFilePath;
    private final ObjectMapper objectMapper;

    public HistoryService(@Value("${telegram.bot.history.file}") String historyFilePath, ObjectMapper objectMapper) {
        this.historyFilePath = historyFilePath;
        this.objectMapper = objectMapper;
    }

    public void save(String username, String message) {
        try {
            File historyFile = getHistoryFile();
            List<HistoryRecord> records = readExistingRecords(historyFile);
            records.add(new HistoryRecord(LocalDateTime.now(), username, message));
            objectMapper.writeValue(historyFile, records);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save history", e);
        }
    }

    public List<HistoryRecord> getHistory(String username) {
        try {
            return readExistingRecords(getHistoryFile()).stream()
                    .filter(r -> r.username().equals(username))
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read history", e);
        }
    }

    public void clearHistory() {
        try {
            objectMapper.writeValue(getHistoryFile(), new ArrayList<>());
        } catch (IOException e) {
            throw new RuntimeException("Failed to clear history", e);
        }
    }

    public void cleanupHistory() {
        try {
            File historyFile = getHistoryFile();
            List<HistoryRecord> records = readExistingRecords(historyFile);
            List<HistoryRecord> uniqueRecords = records.stream()
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(
                                    HistoryRecord::message,
                                    rec -> rec,
                                    (existing, _) -> existing
                            ),
                            map -> new ArrayList<>(map.values())
                    ));
            uniqueRecords.sort(Comparator.comparing(HistoryRecord::timestamp));

            objectMapper.writeValue(historyFile, uniqueRecords);
        } catch (IOException e) {
            throw new RuntimeException("Failed to cleanup history", e);
        }
    }

    private File getHistoryFile() throws IOException {
        File file = new File(historyFilePath);
        if (!file.exists()) {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Files.createFile(file.toPath());
            objectMapper.writeValue(file, new ArrayList<>());
        }
        return file;
    }

    private List<HistoryRecord> readExistingRecords(File file) throws IOException {
        if (file.length() == 0) {
            return new ArrayList<>();
        }
        CollectionType type = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, HistoryRecord.class);
        return objectMapper.readValue(file, type);
    }


}
