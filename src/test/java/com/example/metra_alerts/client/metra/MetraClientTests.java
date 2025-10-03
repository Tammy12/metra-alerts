package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.*;
import com.example.metra_alerts.config.RestTemplateConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.client.RestTemplateAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

// https://www.baeldung.com/spring-dynamicpropertysource
@SpringBootTest(classes = {RestTemplateConfig.class, MetraClient.class, RestTemplateAutoConfiguration.class})
public class MetraClientTests {
    private ObjectMapper objectMapper = new ObjectMapper();
    private MockWebServer mockWebServer;
    private static int portNumber;
    @Autowired
    private MetraClient metraClient;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) throws IOException {
        MockWebServer mockWebServer = new MockWebServer();
        mockWebServer.start();
        portNumber = mockWebServer.getPort();
        registry.add("metra.url", () -> "http://localhost:" + portNumber);
        mockWebServer.close();
    }

    @BeforeEach
    void initialize() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start(portNumber);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.close();
    }

    @Test
    public void testGetMetraAlerts() throws JsonProcessingException, InterruptedException {
        // arrange
        Translation notOperateHeader = Translation.builder()
                .text("UPN 390 Will Not Operate")
                .language("en").build();
        Translation notOperateDesc = Translation.builder()
                .text("Train 390, scheduled to depart Waukegan at 5:35 a.m., will not operate due to positive train control issues. Train 304, scheduled to depart Waukegan at 6:05 a.m., will accommodate all passengers to Chicago.")
                .language("en").build();
        TextContainer notOperateHeaderContainer = TextContainer.builder()
                .translation(List.of(notOperateHeader)).build();
        TextContainer notOperateDescContainer = TextContainer.builder()
                .translation(List.of(notOperateDesc)).build();
        InformedEntity notOperateEntity = InformedEntity.builder()
                .routeId("UP-N").build();
        Alert notOperateAlert = Alert.builder()
                .informedEntity(List.of(notOperateEntity))
                .headerText(notOperateHeaderContainer)
                .descriptionText(notOperateDescContainer).build();
        MetraAlert alert = MetraAlert.builder()
                .alert(notOperateAlert).build();

        MockResponse mockResponse = new MockResponse.Builder()
                .code(200)
                .body(objectMapper.writeValueAsString(List.of(alert)))
                .addHeader("Content-Type", "application/json")
                .build();
        mockWebServer.enqueue(mockResponse);

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).contains(alert);
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
        RecordedRequest recordedRequest = mockWebServer.takeRequest(1L, TimeUnit.SECONDS);
        assertThat(recordedRequest).isNotNull();
        assertThat(recordedRequest.getUrl().toString()).isEqualTo("http://localhost:" + portNumber + "/gtfs/alerts");
        assertThat(recordedRequest.getMethod()).isEqualTo("GET");
        assertThat(recordedRequest.getHeaders().values("Authorization")).isNotEmpty();
    }

    @Test
    public void testGetMetraAlerts_badRequest_returnsEmptyArray() {
        // arrange
        MockResponse mockResponse = new MockResponse.Builder()
                .code(400)
                .build();
        mockWebServer.enqueue(mockResponse);

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }

    @Test
    public void testGetMetraAlerts_unauthorized_returnsEmptyArray() {
        // arrange
        MockResponse mockResponse = new MockResponse.Builder()
                .code(401)
                .build();
        mockWebServer.enqueue(mockResponse);

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }

    @Test
    public void testGetMetraAlerts_forbidden_returnsEmptyArray() {
        // arrange
        MockResponse mockResponse = new MockResponse.Builder()
                .code(403)
                .build();
        mockWebServer.enqueue(mockResponse);

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }

    @Test
    public void testGetMetraAlerts_notFound_returnsEmptyArray() {
        // arrange
        MockResponse mockResponse = new MockResponse.Builder()
                .code(404)
                .build();
        mockWebServer.enqueue(mockResponse);

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }

    @Test
    public void testGetMetraAlerts_serverError_returnsEmptyArray() {
        // arrange
        MockResponse mockResponse = new MockResponse.Builder()
                .code(500)
                .build();
        mockWebServer.enqueue(mockResponse);

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }

    @Test
    public void testGetMetraAlerts_timeout_returnsEmptyArray() {
        // arrange
        MockResponse mockResponse = new MockResponse.Builder()
                .bodyDelay(5, TimeUnit.MINUTES)
                .build();

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
    }

    // connection refused (close the connection)
    @Test
    public void testGetMetraAlerts_connectionRefused_returnsEmptyArray() {
        // arrange
        mockWebServer.close();

        // act
        List<MetraAlert> result = metraClient.getMetraAlerts();

        // assert
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
    }
}
