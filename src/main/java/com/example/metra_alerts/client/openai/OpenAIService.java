package com.example.metra_alerts.client.openai;

import com.example.metra_alerts.exception.BadAIResponseException;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseOutputItem;
import com.openai.models.responses.ResponseOutputMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@Slf4j
public class OpenAIService {
    private OpenAIClient client;
    private OpenAIResponseParser openAIResponseParser;

    public OpenAIService(
            @Value("${openai.apiKey:key}") String key,
            OpenAIResponseParser parser
    ) {
        client = OpenAIOkHttpClient.builder()
                .apiKey(key)
                .build();
        openAIResponseParser = parser;
    }

    public Boolean alertCurrentlyInactive(String header, String description) {
        ResponseCreateParams params = ResponseCreateParams.builder()
                .input("Provide a single yes or no answer. Is it true that this text contains a datetime range, and the current date and time is not within that range: '" + header + " " + description + "'")
                .model(ChatModel.GPT_5_NANO)
                .build();
        Response response = client.responses().create(params);

        if (CollectionUtils.isEmpty(response.output())) {
            log.error("OpenAI API error: no response.");
            return false;
        }

        ResponseOutputMessage message = null;
        for (ResponseOutputItem item : response.output()) {
            if (item.isMessage()) {
                if (item.message().isEmpty()) {
                    log.error("OpenAI API error: empty message.");
                    return false;
                } else {
                    message = item.message().get();
                }
            }
        }

        if (message == null || CollectionUtils.isEmpty(message.content())) {
            log.error("OpenAI API error: no message.");
            return false;
        }

        ResponseOutputMessage.Content content = message.content().get(0);
        if (content.outputText().isEmpty()) {
            log.error("OpenAI API error: empty message text.");
            return false;
        }

        try {
            return openAIResponseParser.responseIsYes(content.outputText().get().text());
        } catch (BadAIResponseException e) {
            log.error("OpenAI API error: bad response", e);
            return false;
        }
    }

}
