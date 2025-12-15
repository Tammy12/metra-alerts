package com.example.metra_alerts.client.openai;

import com.example.metra_alerts.exception.BadAIResponseException;
import org.springframework.stereotype.Service;

@Service
public class OpenAIResponseParser {
    public boolean responseIsYes(String response) throws BadAIResponseException {
        boolean equalsYes = response.replaceAll("[^a-zA-Z]", "").equalsIgnoreCase("yes");
        boolean equalsNo = response.replaceAll("[^a-zA-Z]", "").equalsIgnoreCase("no");

        if (!equalsYes && !equalsNo) {
            throw new BadAIResponseException("Response does not contain 'yes' or 'no'.");
        }

        return equalsYes;
    }
}
