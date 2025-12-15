package com.example.metra_alerts.client.openai;

import com.example.metra_alerts.exception.BadAIResponseException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


public class OpenAIResponseParserTests {
    private OpenAIResponseParser parser;

    public OpenAIResponseParserTests() {
        this.parser = new OpenAIResponseParser();
    }

    @Test
    public void testResponseIsYes_yes_returnsTrue() throws BadAIResponseException {
        // act
        boolean result = parser.responseIsYes("Yes.");

        // assert
        assertThat(result).isTrue();
    }

    @Test
    public void testResponseIsYes_no_returnsFalse() throws BadAIResponseException {
        // act
        boolean result = parser.responseIsYes("No.");

        // assert
        assertThat(result).isFalse();
    }

    @Test
    public void testResponseIsYes_yesNo_throws() {
        // assert
        assertThatThrownBy(() -> {parser.responseIsYes("Yes; No.");}).isInstanceOf(BadAIResponseException.class);
    }

    @Test
    public void testResponseIsYes_missing_throws() {
        // assert
        assertThatThrownBy(() -> {parser.responseIsYes("This cannot be determined.");}).isInstanceOf(BadAIResponseException.class);
    }

    @Test
    public void testResponseIsYes_both_throws() {
        // assert
        assertThatThrownBy(() -> {parser.responseIsYes("This cannot be answered with a yes or no response.");}).isInstanceOf(BadAIResponseException.class);
    }
}
