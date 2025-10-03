package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.InformedEntity;
import com.example.metra_alerts.client.metra.model.MetraAlert;
import com.example.metra_alerts.client.metra.model.TextContainer;
import com.example.metra_alerts.client.metra.model.Translation;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Route;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MetraService {
    private MetraClient metraClient;
    private String alertKeywords;

    public MetraService(
            MetraClient metraClient,
            @Value("${metra.url}")String alertKeywords
    ) {
        this.alertKeywords = alertKeywords;
        this.metraClient = metraClient;
    }

    public List<ServiceDisruptionAlert> getFilteredAlerts() {
        List<ServiceDisruptionAlert> currentAlerts = new ArrayList<>();

        List<MetraAlert> allAlerts = metraClient.getMetraAlerts();
        List<MetraAlert> filteredAlerts = filterAlerts(allAlerts);

        if (CollectionUtils.isEmpty(filteredAlerts)) {
            return currentAlerts;
        }

        for (MetraAlert mAlert : filteredAlerts) {
            List<ServiceDisruptionAlert> cdAlerts = createServiceDisruptionAlerts(mAlert);
            currentAlerts.addAll(cdAlerts);
        }

        return currentAlerts;
    }

    private List<MetraAlert> filterAlerts(List<MetraAlert> metraAlerts) {

        return metraAlerts.stream()
                .filter(metraAlert -> textContainerContains(metraAlert.getAlert().getHeaderText(), List.of("en", "en-US"), "delay", "cancel", "will not operate", "behind schedule")
                        || textContainerContains(metraAlert.getAlert().getDescriptionText(), List.of("en", "en-US"), "delay", "cancel", "will not operate", "behind schedule"))
                .collect(Collectors.toList());
    }

    private boolean textContainerContains(TextContainer textContainer, List<String> languages, String... text) {
        Optional<String> value = getTranslationForLanguage(textContainer, languages);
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

    private Optional<String> getTranslationForLanguage(TextContainer textContainer, List<String> languages) {
        if (textContainer == null ) {
            return Optional.empty();
        }

        for(Translation translation : textContainer.getTranslation()) {
            if (languages.contains(translation.getLanguage())) {
                return Optional.of(translation.getText());
            }
        }
        return Optional.empty();
    }

    private List<ServiceDisruptionAlert> createServiceDisruptionAlerts(MetraAlert alert) {
        List<ServiceDisruptionAlert> createdAlerts = new ArrayList<>();

        Optional<String> headerText = getTranslationForLanguage(alert.getAlert().getHeaderText(), List.of("en", "en-US"));
        Optional<String> descText = getTranslationForLanguage(alert.getAlert().getDescriptionText(), List.of("en", "en-US"));
        List<InformedEntity> entities = alert.getAlert().getInformedEntity();

        if (CollectionUtils.isEmpty(entities)) {
            // AlertForwardingService sends alerts to all departures when route is null
            ServiceDisruptionAlert cdAlert = ServiceDisruptionAlert.builder()
                    .route(null)
                    .header(headerText.orElse(null))
                    .description(descText.orElse(null))
                    .build();
            return List.of(cdAlert);
        }

        for (InformedEntity entity : entities) {
            String routeId = entity.getRouteId();
            Route route = routeId == null ? null : Route.fromRouteId(routeId);
            ServiceDisruptionAlert cdAlert = ServiceDisruptionAlert.builder()
                    .route(route)
                    .header(headerText.orElse(null))
                    .description(descText.orElse(null))
                    .build();
            createdAlerts.add(cdAlert);
        }

        return createdAlerts;
    }
}

