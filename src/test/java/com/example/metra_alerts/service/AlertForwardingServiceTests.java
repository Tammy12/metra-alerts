package com.example.metra_alerts.service;

import com.example.metra_alerts.client.metra.MetraService;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.Type;
import com.example.metra_alerts.repository.DepartureRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AlertForwardingServiceTests {
    @Mock
    private MetraService metraService;
    @Mock
    private DepartureRepository departureRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private CurrentTimeService currentTimeService;
    @InjectMocks
    private AlertForwardingService alertForwardingService;

    @Test
    public void testSendAlerts() {
        when(metraService.getAlerts()).thenReturn(List.of());
        Departure departure = Departure.builder()
                .id(12)
                .userId(44)
                .route(Route.BNSF)
                .time(LocalTime.NOON)
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departure));

        alertForwardingService.sendAlerts();
        verify(departureRepository).findAll();
        verifyNoMoreInteractions(departureRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendAlerts_allDeparturesUpcoming_noAlertResets() {
        // arrange
        when(metraService.getAlerts()).thenReturn(List.of());

        ZonedDateTime now = ZonedDateTime.of(
                LocalDateTime.of(2025, 12, 13, 16, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);

        LocalDate date = LocalDate.of(2025, 12, 13);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);

        Departure upcomingAndAlerted_Later = Departure.builder()
                .id(12)
                .userId(44)
                .route(Route.HC)
                .time(LocalTime.of(17, 59))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();

        Departure upcomingAndAlerted_Soon = Departure.builder()
                .id(14)
                .userId(33)
                .route(Route.RI)
                .time(LocalTime.of(16, 0))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();

        LocalDate dateLA = LocalDate.of(2025, 12, 13);
        when(currentTimeService.nowLocalDate("America/Los_Angeles")).thenReturn(dateLA);

        Departure upcomingAndAlerted_LA = Departure.builder()
                .id(17)
                .userId(55)
                .route(Route.UPNW)
                .time(LocalTime.of(15, 0))
                .timeZone("America/Los_Angeles")
                .alerted(true)
                .build();

        Departure upcomingNotAlerted = Departure.builder()
                .id(18)
                .userId(88)
                .route(Route.RI)
                .time(LocalTime.of(16, 30))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();

        when(departureRepository.findAll()).thenReturn(List.of(
                upcomingAndAlerted_Later,
                upcomingAndAlerted_Soon,
                upcomingAndAlerted_LA,
                upcomingNotAlerted));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(departureRepository, never()).save(any());
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendAlerts_japanDaylightSavings_noAlertReset() {
        // arrange
        when(metraService.getAlerts()).thenReturn(List.of());
        ZonedDateTime nowDaylightSavings = ZonedDateTime.of(
                LocalDateTime.of(2025, 6, 20, 16, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(nowDaylightSavings);

        LocalDate dateTokyo = LocalDate.of(2025, 6, 21);
        when(currentTimeService.nowLocalDate("Asia/Tokyo")).thenReturn(dateTokyo);

        Departure daylightSavings = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.HC)
                .time(LocalTime.of(6, 30))
                .timeZone("Asia/Tokyo")
                .alerted(true)
                .build();

        when(departureRepository.findAll()).thenReturn(List.of(daylightSavings));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(departureRepository).findAll();
        verifyNoMoreInteractions(departureRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendAlerts_japanStandardTime_alertReset() {
        // arrange
        ZonedDateTime nowStandardTime = ZonedDateTime.of(
                LocalDateTime.of(2025, 1, 14, 16, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(nowStandardTime);

        LocalDate dateTokyo = LocalDate.of(2025, 1, 15);
        when(currentTimeService.nowLocalDate("Asia/Tokyo")).thenReturn(dateTokyo);
        Departure standardTime = Departure.builder()
                .id(15)
                .userId(55)
                .route(Route.MDN)
                .time(LocalTime.of(6, 30))
                .timeZone("Asia/Tokyo")
                .alerted(true)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(standardTime));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(departureRepository).findAll();
        verify(departureRepository).save(standardTime.toBuilder().alerted(false).build());
        verifyNoMoreInteractions(departureRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendAlerts_alertsOff_noAlertResets() {
        // arrange
        when(metraService.getAlerts()).thenReturn(List.of());
        LocalDate date = LocalDate.of(2025, 2, 14);
        ZonedDateTime now = ZonedDateTime.of(
               date,
                LocalTime.of(2, 45),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);

        Departure upcoming = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.ME)
                .time(LocalTime.of(3, 0))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();

        Departure notUpcoming = Departure.builder()
                .id(14)
                .userId(44)
                .route(Route.RI)
                .time(LocalTime.of(6, 15))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();

        when(departureRepository.findAll()).thenReturn(List.of(upcoming, notUpcoming));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(departureRepository).findAll();
        verifyNoMoreInteractions(departureRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendAlerts_departuresNotUpcomingAlertsOn_alertResets() {
        // arrange
        when(metraService.getAlerts()).thenReturn(List.of());
        LocalDate date = LocalDate.of(2025, 3, 13);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(12, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);

        Departure future = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.UPN)
                .time(LocalTime.of(2, 1))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();

        Departure past = Departure.builder()
                .id(17)
                .userId(77)
                .route(Route.UPW)
                .time(LocalTime.of(11, 58))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(future, past));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(departureRepository).save(future.toBuilder().alerted(false).build());
        verify(departureRepository).save(past.toBuilder().alerted(false).build());
        verifyNoInteractions(emailService);
    }

    // comment: where should i be testing to see if fields in Departure, CanceledOrDelayedAlert, etc could be null?
    @Test
    public void testSendAlerts_noAlertsOnRoute_noEmails() {
        // arrange
        ServiceDisruptionAlert alertHC = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .build();
        ServiceDisruptionAlert alertUPW = ServiceDisruptionAlert.builder()
                .route(Route.UPW)
                .build();
        when(metraService.getAlerts()).thenReturn(List.of(alertHC, alertUPW));

        LocalDate date = LocalDate.of(2025, 4, 2);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(2, 30),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);

        Departure departureRI = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.RI)
                .time(LocalTime.of(2, 33))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departureME = Departure.builder()
                .id(13)
                .userId(33)
                .route(Route.ME)
                .time(LocalTime.of(4, 29))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departureUPNW = Departure.builder()
                .id(15)
                .userId(55)
                .route(Route.UPNW)
                .time(LocalTime.of(3, 30))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departureRI, departureME, departureUPNW));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verifyNoInteractions(emailService);
        verify(departureRepository).findAll();
        verifyNoMoreInteractions(departureRepository);
    }

    @Test
    public void testSendAlerts_someRoutesHaveAlerts_sendSomeEmails() {
        // arrange
        ServiceDisruptionAlert alertME = ServiceDisruptionAlert.builder()
                .route(Route.ME)
                .build();
        ServiceDisruptionAlert alertMDN = ServiceDisruptionAlert.builder()
                .route(Route.MDN)
                .build();
        when(metraService.getAlerts()).thenReturn(List.of(alertME, alertMDN));

        LocalDate date = LocalDate.of(2025, 9, 19);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(8, 45),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);
        Departure departureRI = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.RI)
                .time(LocalTime.of(9, 0))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departureMDN = Departure.builder()
                .id(13)
                .userId(33)
                .route(Route.MDN)
                .time(LocalTime.of(9, 15))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departureMDN2 = Departure.builder()
                .id(15)
                .userId(55)
                .route(Route.MDN)
                .time(LocalTime.of(10, 0))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departureRI, departureMDN, departureMDN2));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(emailService, times(2)).send();
        verify(departureRepository).save(departureMDN.toBuilder().alerted(true).build());
        verify(departureRepository).save(departureMDN2.toBuilder().alerted(true).build());
        verify(departureRepository, never()).save(departureRI.toBuilder().alerted(true).build());
    }

    @Test
    public void testSendAlerts_routeHasMultipleAlerts_sendMultipleEmails() {
        // arrange
        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .type(Type.DELAYED)
                .header("Oh no, you've been delayed")
                .build();
        ServiceDisruptionAlert alert2 = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .type(Type.DELAYED)
                .header("Great, you've been delayed some more")
                .build();
        when(metraService.getAlerts()).thenReturn(List.of(alert1, alert2));

        LocalDate date = LocalDate.of(2026, 7, 29);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(20, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);
        Departure departure = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.HC)
                .time(LocalTime.of(21, 15))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departure));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(emailService, times(2)).send(); // comment: hm! what is the proper behavior here??
        verify(departureRepository, times(2)).save(departure.toBuilder().alerted(true).build());
    }

    @Test
    public void testSendAlerts_routeNullInAlert_sendEmails() {
        // arrange
        ServiceDisruptionAlert alert = ServiceDisruptionAlert.builder().build();
        when(metraService.getAlerts()).thenReturn(List.of(alert));

        LocalDate date = LocalDate.of(2025, 11, 24);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(12, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);
        Departure departureUPN = Departure.builder()
                .id(12)
                .userId(22)
                .route(Route.UPN)
                .time(LocalTime.of(13, 10))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departureRI = Departure.builder()
                .id(17)
                .userId(77)
                .route(Route.RI)
                .time(LocalTime.of(12, 55))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departureRI, departureUPN));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(emailService, times(2)).send();
        verify(departureRepository).save(departureUPN.toBuilder().alerted(true).build());
        verify(departureRepository).save(departureRI.toBuilder().alerted(true).build());
    }

    @Test
    public void testSendAlerts_routeAlreadyAlerted_noEmails() {
        // arrange
        ServiceDisruptionAlert alertHC = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .build();
        when(metraService.getAlerts()).thenReturn(List.of(alertHC));

        LocalDate date = LocalDate.of(2025, 1, 20);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(21, 0),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);
        Departure departure = Departure.builder()
                .id(13)
                .userId(33)
                .route(Route.HC)
                .time(LocalTime.of(21, 5))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departure));

        // act
        alertForwardingService.sendAlerts();

        // assert
        verifyNoInteractions(emailService);
        verify(departureRepository).findAll();
        verifyNoMoreInteractions(departureRepository);
    }
}
