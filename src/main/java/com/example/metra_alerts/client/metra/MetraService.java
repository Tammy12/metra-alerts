package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.InformedEntity;
import com.example.metra_alerts.client.metra.model.MetraAlert;
import com.example.metra_alerts.client.metra.model.TextContainer;
import com.example.metra_alerts.client.metra.model.Translation;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.Type;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MetraService {
    private MetraClient metraClient;

    public List<ServiceDisruptionAlert> getAlerts() {
        List<ServiceDisruptionAlert> currentAlerts = new ArrayList<>();

        List<MetraAlert> allAlerts = metraClient.getAllAlerts();
        List<MetraAlert> filteredAlerts = filterAlerts(allAlerts);

        if (CollectionUtils.isEmpty(filteredAlerts)) {
            return currentAlerts;
        }

        for (MetraAlert mAlert : filteredAlerts) {
            List<ServiceDisruptionAlert> cdAlerts = createCanceledOrDelayedAlerts(mAlert);
            currentAlerts.addAll(cdAlerts);
        }

        return currentAlerts;
    }

    private List<MetraAlert> filterAlerts(List<MetraAlert> metraAlerts) {
        return metraAlerts.stream()
                .filter(metraAlert -> textContainerContains(metraAlert.getAlert().getHeaderText(), "en", "delay", "cancel", "not operate", "behind schedule"))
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
            if(translation.getLanguage().contains(language)) {
                return Optional.of(translation.getText());
            }
        }
        return Optional.empty();
    }

    private List<ServiceDisruptionAlert> createCanceledOrDelayedAlerts(MetraAlert alert) {
        List<ServiceDisruptionAlert> createdAlerts = new ArrayList<>();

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
            ServiceDisruptionAlert cdAlert = ServiceDisruptionAlert.builder()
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

