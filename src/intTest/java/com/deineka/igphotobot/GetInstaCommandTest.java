package com.deineka.igphotobot;

import com.deineka.igphotobot.model.Command;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.context.TestPropertySource;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WireMockTest(httpPort = 8089)
@TestPropertySource(properties = {
        "INSTALOADER_BASE_URL=http://localhost:8089/instaloader/images/{username}"
})
class GetInstaCommandTest extends AbstractCommandTest {

    @Value("classpath:instaloader-response.txt")
    private Resource instaloaderResponse;

    @Test
    void testGetInstaCommand() throws IOException, TelegramApiException {

        stubFor(get(urlEqualTo("/instaloader/images/" + TEST_USERNAME))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(instaloaderResponse.getContentAsString(StandardCharsets.UTF_8)))
        );
        when(telegramClient.sendMediaBatch(eq(CHAT_ID), any())).thenReturn(List.of(200, 300));

        Update update = createMockUpdate(Command.INSTAGRAM.getCommand() + "_" + TEST_USERNAME);
        updateConsumer.consume(update);

        verify(telegramClient).sendMediaBatch(eq(CHAT_ID), argThat(media -> media.size() == 2));
        verify(scheduler).schedule(any(Runnable.class), eq(300L), eq(TimeUnit.SECONDS));
    }
}
