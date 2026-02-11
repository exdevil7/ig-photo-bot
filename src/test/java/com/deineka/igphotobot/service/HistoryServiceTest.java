package com.deineka.igphotobot.service;

import com.deineka.igphotobot.model.HistoryRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    private static final String EXAMPLE_USER = "user123";
    private static final String EXAMPLE_MESSAGE = "/cmd_param";
    private static final String HISTORY_FILENAME = "history.json";

    private ObjectMapper objectMapper;
    private HistoryService historyService;
    private File tempFile;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        tempFile = tempDir.resolve(HISTORY_FILENAME).toFile();
        objectMapper = new ObjectMapper().findAndRegisterModules();
        objectMapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
        historyService = new HistoryService(tempFile.getAbsolutePath(), objectMapper);
    }

    @Test
    void testSave_CreatesNewRecordSuccessfully() throws IOException {
        // Act
        historyService.save(EXAMPLE_USER, EXAMPLE_MESSAGE);

        // Assert
        List<HistoryRecord> records = readRecords();
        assertEquals(1, records.size());
        HistoryRecord rec = records.getFirst();
        assertEquals(EXAMPLE_USER, rec.username());
        assertEquals(EXAMPLE_MESSAGE, rec.message());
        assertNotNull(rec.timestamp());
    }

    @Test
    void testSave_AddsNewRecordToExistingFile() throws IOException {
        // Arrange
        HistoryRecord existingRecord = createRecord("user1", "Old Message", 10);
        writeRecords(List.of(existingRecord));

        // Act
        historyService.save(EXAMPLE_USER, EXAMPLE_MESSAGE);

        // Assert
        List<HistoryRecord> records = readRecords();
        assertEquals(2, records.size());
        HistoryRecord newRecord = records.stream()
                .filter(r -> r.username().equals(EXAMPLE_USER) && r.message().equals(EXAMPLE_MESSAGE))
                .findAny()
                .orElse(null);
        assertNotNull(newRecord);
        assertEquals(EXAMPLE_USER, newRecord.username());
        assertEquals(EXAMPLE_MESSAGE, newRecord.message());
        assertNotNull(newRecord.timestamp());
    }

    @Test
    void save_throwsRuntimeException_onIoException() {
        // Arrange
        ObjectMapper faultyMapper = new ObjectMapper() {
            @Override
            public void writeValue(File resultFile, Object value) throws IOException {
                throw new IOException("Simulated IOException");
            }
        };
        HistoryService serviceWithFault = new HistoryService(tempFile.getAbsolutePath(), faultyMapper);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> serviceWithFault.save(EXAMPLE_USER, EXAMPLE_MESSAGE));
        assertTrue(exception.getMessage().contains("Failed to save history"));
    }

    @Test
    void testGetHistory_ReturnsRecordsForGivenUser() throws IOException {
        // Arrange
        HistoryRecord record1 = createRecord("user1", "First message", 10);
        HistoryRecord record2 = createRecord(EXAMPLE_USER, "Second message", 5);
        HistoryRecord record3 = createRecord(EXAMPLE_USER, "Third message", 2);
        writeRecords(List.of(record1, record2, record3));

        // Act
        List<HistoryRecord> userHistory = historyService.getHistory(EXAMPLE_USER);

        // Assert
        assertEquals(2, userHistory.size());
        assertTrue(userHistory.stream().allMatch(r -> r.username().equals(EXAMPLE_USER)));
        assertEquals("Second message", userHistory.get(0).message());
        assertEquals("Third message", userHistory.get(1).message());
    }

    @Test
    void testGetHistory_ReturnsEmptyListWhenNoRecordsForUser() throws IOException {
        // Arrange
        HistoryRecord record1 = createRecord("user1", "First message", 10);
        HistoryRecord record2 = createRecord("user2", "Second message", 5);
        writeRecords(List.of(record1, record2));

        // Act
        List<HistoryRecord> userHistory = historyService.getHistory(EXAMPLE_USER);

        // Assert
        assertTrue(userHistory.isEmpty());
    }

    @Test
    void testClearHistory_ClearsAllRecordsSuccessfully() throws IOException {
        // Arrange
        HistoryRecord record1 = createRecord("user1", "Message1", 10);
        HistoryRecord record2 = createRecord(EXAMPLE_USER, "Message2", 5);
        writeRecords(List.of(record1, record2));

        // Act
        historyService.clearHistory();

        // Assert
        List<HistoryRecord> records = readRecords();
        assertTrue(records.isEmpty(), "History file should be empty after clearHistory is called.");
    }

    @Test
    void testCleanupHistory_RemovesDuplicateMessages() throws IOException {
        // Arrange
        HistoryRecord record1 = createRecord("user1", "Duplicate Message", 10);
        HistoryRecord record2 = createRecord("user2", "Duplicate Message", 9);
        HistoryRecord record3 = createRecord("user3", "Unique Message", 5);
        writeRecords(List.of(record1, record2, record3));

        // Act
        historyService.cleanupHistory();

        // Assert
        List<HistoryRecord> records = readRecords();
        assertEquals(2, records.size(), "There should be only two unique records after cleanup.");
        assertTrue(records.stream().anyMatch(r -> r.message().equals("Duplicate Message")));
        assertTrue(records.stream().anyMatch(r -> r.message().equals("Unique Message")));
    }

    private List<HistoryRecord> readRecords() throws IOException {
        return objectMapper.readValue(tempFile, objectMapper.getTypeFactory()
                .constructCollectionType(List.class, HistoryRecord.class));
    }

    private void writeRecords(List<HistoryRecord> records) throws IOException {
        objectMapper.writeValue(tempFile, records);
    }

    private HistoryRecord createRecord(String user, String message, int minutesAgo) {
        return new HistoryRecord(LocalDateTime.now().minusMinutes(minutesAgo), user, message);
    }
}