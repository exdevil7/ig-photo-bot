package com.deineka.igphotobot;

import com.deineka.igphotobot.client.TelegramClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.telegram.telegrambots.meta.api.objects.User;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HealthCheckTest {
    private static final String USER_NAME = "test";
    private static final String ACTUATOR_HEALTH_URL = "/actuator/health";
    private static final String EVA_COMPONENT_PATH = "$.components.eva";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TelegramClient telegramClient;

    @Test
    void shouldReturnUpWhenTelegramIsHealthy() throws Exception {
        User mockUser = new User(1L, USER_NAME, false);
        mockUser.setUserName(USER_NAME);
        when(telegramClient.getMe()).thenReturn(mockUser);

        performHealthCheck()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath(EVA_COMPONENT_PATH + ".status").value("UP"))
                .andExpect(jsonPath(EVA_COMPONENT_PATH + ".details.botName").value(USER_NAME));
    }

    @Test
    void shouldReturnDownWhenTelegramFails() throws Exception {
        when(telegramClient.getMe()).thenThrow(new RuntimeException("API connection failed"));

        performHealthCheck()
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath(EVA_COMPONENT_PATH + ".status").value("DOWN"))
                .andExpect(jsonPath(EVA_COMPONENT_PATH + ".details.reason").value("Failed to connect to Telegram API"));
    }

    private ResultActions performHealthCheck() throws Exception {
        return mockMvc.perform(get(ACTUATOR_HEALTH_URL));
    }
}