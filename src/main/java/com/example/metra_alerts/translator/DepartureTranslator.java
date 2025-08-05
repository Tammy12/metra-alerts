package com.example.metra_alerts.translator;

import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.DepartureDto;
import org.springframework.stereotype.Service;

import static java.time.ZoneId.of;

@Service
public class DepartureTranslator {
    public Departure DtoToEntity(DepartureDto dto) {
        return Departure.builder()
                .id(dto.getId())
                .route(dto.getRoute())
                .time(dto.getTime())
                .timeZone(dto.getTimeZone().toString())
                .currentAlert(dto.getCurrentAlert())
                .build();
    }

    public DepartureDto EntityToDto(Departure entity) {
        return DepartureDto.builder()
                .id(entity.getId())
                .route(entity.getRoute())
                .time(entity.getTime())
                .timeZone(of(entity.getTimeZone()))
                .currentAlert(entity.getCurrentAlert())
                .build();
    }
}
