package com.example.metra_alerts.service;

import com.example.metra_alerts.model.CanceledOrDelayedAlert;
import com.example.metra_alerts.model.MetraAlert;
import lombok.AllArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MetraApiClientService {
    // COMMENT: use RestTemplate
    private RestTemplate restTemplate; // how does it know to use my config?
    private final String url = "https://gtfsapi.metrarail.com";
//    private WebClient webClient; // should i use restclient instead? but says it's blocking.

    public List<CanceledOrDelayedAlert> getAlerts() {
        ResponseEntity<List<MetraAlert>> response = this.restTemplate.exchange(this.url + "/gtfs/alerts", HttpMethod.GET, null, new ParameterizedTypeReference<List<MetraAlert>>() {
        });
        List<MetraAlert> filteredAlerts = filterAlerts(response.getBody()); // could be no body or exception!!

        List<CanceledOrDelayedAlert> currentAlerts = new ArrayList<>();
        for (MetraAlert mAlert : filteredAlerts) {
            Optional<CanceledOrDelayedAlert> cdAlert = createCanceledOrDelayedAlert(mAlert);
            if (cdAlert.isPresent()) {
                currentAlerts.add(cdAlert.get());
            }
        }
        return currentAlerts;
    }

    public List<MetraAlert> filterAlerts(List<MetraAlert> allAlerts) {
        return allAlerts.stream()
                .filter(mAlert -> mAlert.getAlert().getHeader_text().getTranslation().stream()
                        .anyMatch(header -> header.getText().toLowerCase().contains("delay")
                                || header.getText().toLowerCase().contains("cancel")))
                .collect(Collectors.toList());
    }

    public Optional<CanceledOrDelayedAlert> createCanceledOrDelayedAlert(MetraAlert alert) {
        Optional<String> routeId = alert.getAlert().getInformed_entity().stream()
                .findFirst()
                .map(entity -> entity.getRoute_id());
        Boolean isDelayed = alert.getAlert().getHeader_text().getTranslation().stream()
                .anyMatch(header -> header.getText().toLowerCase().contains("delay"));
        Optional<String> headerText = alert.getAlert().getHeader_text().getTranslation().stream()
                .filter(header -> header.getLanguage().equals("en"))
                .findFirst()
                .map(header -> header.getText());
        Optional<String> descText = alert.getAlert().getDescription_text().getTranslation().stream()
                .filter(desc -> desc.getLanguage().equals("en"))
                .findFirst()
                .map(desc -> desc.getText());

        if (headerText.isPresent()) {
            CanceledOrDelayedAlert cdAlert = CanceledOrDelayedAlert.builder()
                    .routeId(routeId.orElse(null))
                    .delayed(isDelayed)
                    .header(headerText.get())
                    .description(descText.orElse(null))
                    .build();
            return Optional.of(cdAlert);
        } else {
            return Optional.empty();
        }
    }
}

