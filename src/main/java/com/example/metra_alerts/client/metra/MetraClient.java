package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.MetraAlert;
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
// COMMENT: use com.squareup.okhttp3:mockwebserver:5.1.0 for testing if you google it you'll find some tutorials
public class MetraClient {
    private RestTemplate restTemplate;
    private String url;

    public MetraClient(
            @Value("${metra.url}")String url,
            RestTemplate restTemplate
    ) {
        this.url = url;
        this.restTemplate = restTemplate;
    }

    public List<MetraAlert> getAllAlerts() {
        try {
            ResponseEntity<List<MetraAlert>> response = this.restTemplate.exchange(this.url + "/gtfs/alerts", HttpMethod.GET, null, new ParameterizedTypeReference<List<MetraAlert>>() {
            });

            return response.getBody();
        } catch (RestClientException e) {
            System.out.println(e.getMessage());
            // how to log?
            return new ArrayList<>();
        }
    }
}
