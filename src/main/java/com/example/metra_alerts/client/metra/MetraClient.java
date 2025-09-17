package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.InformedEntity;
import com.example.metra_alerts.client.metra.model.MetraAlert;
import com.example.metra_alerts.client.metra.model.TextContainer;
import com.example.metra_alerts.client.metra.model.Translation;
import com.example.metra_alerts.model.CanceledOrDelayedAlert;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.Type;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
// COMMENT: use com.squareup.okhttp3:mockwebserver:5.1.0 for testing if you google it you'll find some tutorials
public class MetraClient {
    private RestTemplate restTemplate;
    private String url;

    public MetraClient(@Value("${metra.url})")String url) {
        this.url = url;
    }

    public List<CanceledOrDelayedAlert> getAlerts() {
        List<CanceledOrDelayedAlert> currentAlerts = new ArrayList<>();
        try {
            ResponseEntity<List<MetraAlert>> response = this.restTemplate.exchange(this.url + "/gtfs/alerts", HttpMethod.GET, null, new ParameterizedTypeReference<List<MetraAlert>>() {
            });

            if (CollectionUtils.isEmpty(response.getBody())) {
                return currentAlerts;
            }

            List<MetraAlert> filteredAlerts = filterAlerts(response.getBody());

            for (MetraAlert mAlert : filteredAlerts) {
                List<CanceledOrDelayedAlert> cdAlerts = createCanceledOrDelayedAlerts(mAlert);
                currentAlerts.addAll(cdAlerts);
            }
        } catch (RestClientException e) {
            // how to log?
        }

        return currentAlerts;
    }

    private List<MetraAlert> filterAlerts(List<MetraAlert> metraAlerts) {
        return metraAlerts.stream()
                .filter(metraAlert -> textContainerContains(metraAlert.getAlert().getHeaderText(), "en", "delay", "cancel", "not operate"))
                .collect(Collectors.toList());
    }

    private boolean textContainerContains(TextContainer textContainer, String language, String... text) {
        Optional<String> value = getTranslation(textContainer, language);
        if(value.isEmpty()) {
            return false;
        }
        for(String textItem : text) {
            if(value.get().toLowerCase().contains(textItem)) {
                return true;
            }
        }
        return false;
    }

    private Optional<String> getTranslation(TextContainer textContainer, String language) {
        for(Translation translation : textContainer.getTranslation()) {
            if(translation.getLanguage().equalsIgnoreCase(language)) {
                return Optional.of(translation.getText());
            }
        }
        return Optional.empty();
    }

    private List<CanceledOrDelayedAlert> createCanceledOrDelayedAlerts(MetraAlert alert) {
        List<CanceledOrDelayedAlert> createdAlerts = new ArrayList<>();

        Optional<String> headerText = getTranslation(alert.getAlert().getHeaderText(), "en");
        Optional<String> descText = getTranslation(alert.getAlert().getDescriptionText(), "en");

        Type type;
        if (headerText.get().toLowerCase().contains("delay")) {
            type = Type.DELAYED;
        } else if (headerText.get().toLowerCase().contains("cancel")) {
            type = Type.CANCELED;
        } else if (headerText.get().toLowerCase().contains("not operate")) {
            type = Type.CANCELED;
        } else {
            return createdAlerts;
        }

        for (InformedEntity entity : alert.getAlert().getInformedEntity()) {
            Route route = Route.fromRouteId(entity.getRouteId());
            CanceledOrDelayedAlert cdAlert = CanceledOrDelayedAlert.builder()
                    .route(route)
                    .type(type)
                    .header(headerText.get())
                    .description(descText.orElse(null))
                    .build();
            createdAlerts.add(cdAlert);
        }

        return createdAlerts;
    }
}

