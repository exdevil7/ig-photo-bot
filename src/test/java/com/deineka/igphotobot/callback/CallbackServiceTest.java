package com.deineka.igphotobot.callback;

import com.deineka.igphotobot.callback.handlers.CommandHandler;
import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CallbackServiceTest {

    private static final String IG_COMMAND = "/ig";
    private static final String CALLBACK_COMMAND = "/callback";
    private static final String SUCCESS_MSG = "Command handled successfully";
    private static final String DEFAULT_MSG = "Default handler used";

    @Test
    void handle_shouldDelegateToCorrectHandler_whenCommandIsValid() {
        CommandHandler mockHandler = mockHandlerWith(IG_COMMAND, SUCCESS_MSG);
        CallbackService callbackService = new CallbackService(List.of(mockHandler));

        HandlerResult actual = callbackService.handle(createUpdateWithText(IG_COMMAND.concat("_param")));

        assertEquals(SUCCESS_MSG, actual.getMessage());
    }

    @Test
    void handle_shouldFallbackToDefaultHandler() {
        CommandHandler defaultHandler = mockHandlerWith(Command.DEFAULT.getCommand(), DEFAULT_MSG);
        CallbackService callbackService = new CallbackService(List.of(defaultHandler));

        HandlerResult actual = callbackService.handle(createUpdateWithText("/unknownCommand"));
        assertEquals(DEFAULT_MSG, actual.getMessage());

        actual = callbackService.handle(new Update());
        assertEquals(DEFAULT_MSG, actual.getMessage());
    }

    @Test
    void handle_shouldProcessCallbackQuery_whenUpdateHasCallbackQuery() {
        String callbackMsg = "Callback query processed";
        CommandHandler callbackHandler = mockHandlerWith(CALLBACK_COMMAND, callbackMsg);
        CallbackService callbackService = new CallbackService(List.of(callbackHandler));

        HandlerResult actual = callbackService.handle(createUpdateWithCallback());

        assertEquals(callbackMsg, actual.getMessage());
    }

    private CommandHandler mockHandlerWith(String identifier, String resultMsg) {
        CommandHandler handler = mock(CommandHandler.class);
        when(handler.getCommandIdentifier()).thenReturn(identifier);
        when(handler.handle(any(Update.class))).thenReturn(new HandlerResult(resultMsg));
        return handler;
    }

    private Update createUpdateWithText(String text) {
        Update update = new Update();
        Message message = new Message();
        message.setText(text);
        update.setMessage(message);
        return update;
    }

    private Update createUpdateWithCallback() {
        Update update = new Update();
        CallbackQuery callbackQuery = new CallbackQuery();
        callbackQuery.setData(CallbackServiceTest.CALLBACK_COMMAND);
        update.setCallbackQuery(callbackQuery);
        return update;
    }
}