package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.MetraAlert;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service // comment: should this be a service?
@AllArgsConstructor
@Slf4j
public class MetraClient {
    private RestTemplate restTemplate;

    public List<MetraAlert> getMetraAlerts() {
        try {
            ResponseEntity<List<MetraAlert>> response = this.restTemplate.exchange("/gtfs/alerts", HttpMethod.GET, null, new ParameterizedTypeReference<List<MetraAlert>>() {
            });

            return response.getBody();
        } catch (RestClientException e) {
            log.error("Metra API request error: ", e);
            return new ArrayList<>();
        }
    }
}
