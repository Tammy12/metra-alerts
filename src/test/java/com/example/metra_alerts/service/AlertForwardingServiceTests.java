package com.example.metra_alerts.service;

import com.example.metra_alerts.client.metra.MetraService;
import com.example.metra_alerts.client.openai.OpenAIService;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.User;
import com.example.metra_alerts.repository.DepartureRepository;
import com.example.metra_alerts.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AlertForwardingServiceTests {
    @Mock
    private MetraService metraService;
    @Mock
    private DepartureRepository departureRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private CurrentTimeService currentTimeService;
    @Mock
    private OpenAIService openAIService;
    @InjectMocks
    private AlertForwardingService alertForwardingService;

    @Test
    public void testSendAlerts_allDeparturesUpcoming_noAlertResets() {
        // arrange
        when(metraService.getFilteredAlerts()).thenReturn(List.of());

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
        when(metraService.getFilteredAlerts()).thenReturn(List.of());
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
        when(metraService.getFilteredAlerts()).thenReturn(List.of());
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
        when(metraService.getFilteredAlerts()).thenReturn(List.of());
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
        when(metraService.getFilteredAlerts()).thenReturn(List.of(alertHC, alertUPW));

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
                .header("Alert header 1")
                .description("Description 1")
                .build();
        ServiceDisruptionAlert alertMDN = ServiceDisruptionAlert.builder()
                .route(Route.MDN)
                .header("Alert header 2")
                .description("Description 2")
                .build();
        when(metraService.getFilteredAlerts()).thenReturn(List.of(alertME, alertMDN));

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
                .userId(22)
                .route(Route.MDN)
                .time(LocalTime.of(9, 15))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departureMDN2 = Departure.builder()
                .id(15)
                .userId(22)
                .route(Route.MDN)
                .time(LocalTime.of(10, 0))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departureRI, departureMDN, departureMDN2));
        User user = User.builder()
                .id(22)
                .email("noreply@baeldung.com")
                .phoneNumber("+16301231234")
                .build();
        when(userRepository.findById(22)).thenReturn(Optional.of(user));
        when(emailService.send(any(), any(), any(), any())).thenReturn(true);
        when(openAIService.alertCurrentlyInactive(any(), any())).thenReturn(false);

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(emailService, times(2)).send(anyString(), any(), anyString(), anyString());
        verify(departureRepository).save(departureMDN.toBuilder().alerted(true).build());
        verify(departureRepository).save(departureMDN2.toBuilder().alerted(true).build());
        verify(departureRepository, never()).save(departureRI.toBuilder().alerted(true).build());
    }

    @Test
    public void testSendAlerts_routeHasMultipleAlerts_sendMultipleEmails() {
        // arrange
        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .header("Oh no, you've been delayed")
                .description("Delay message")
                .build();
        ServiceDisruptionAlert alert2 = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .header("Great, you've been delayed some more")
                .description("More delay message")
                .build();
        when(metraService.getFilteredAlerts()).thenReturn(List.of(alert1, alert2));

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
        User user = User.builder()
                .id(22)
                .email("noreply@baeldung.com")
                .phoneNumber("+16301231234")
                .build();
        when(userRepository.findById(22)).thenReturn(Optional.of(user));
        when(emailService.send(any(), any(), any(), any())).thenReturn(true);
        when(openAIService.alertCurrentlyInactive(any(), any())).thenReturn(false);

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(emailService, times(2)).send(anyString(), any(), anyString(), anyString()); // comment: hm! what is the proper behavior here??
        verify(departureRepository, times(2)).save(departure.toBuilder().alerted(true).build());
    }

    @Test
    public void testSendAlerts_routeNullInAlert_sendEmails() {
        // arrange
        ServiceDisruptionAlert alert = ServiceDisruptionAlert.builder()
                .header("Whoo an alert")
                .description("Here is description").build();
        when(metraService.getFilteredAlerts()).thenReturn(List.of(alert));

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
                .userId(22)
                .route(Route.RI)
                .time(LocalTime.of(12, 55))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departureRI, departureUPN));
        User user = User.builder()
                .id(22)
                .email("noreply@baeldung.com")
                .phoneNumber("+16301231234")
                .build();
        when(userRepository.findById(22)).thenReturn(Optional.of(user));
        when(emailService.send(any(), any(), any(), any())).thenReturn(true);
        when(openAIService.alertCurrentlyInactive(any(), any())).thenReturn(false);

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(emailService, times(2)).send(anyString(), any(), anyString(), anyString());
        verify(departureRepository).save(departureUPN.toBuilder().alerted(true).build());
        verify(departureRepository).save(departureRI.toBuilder().alerted(true).build());
    }

    @Test
    public void testSendAlerts_routeAlreadyAlerted_noEmails() {
        // arrange
        ServiceDisruptionAlert alertHC = ServiceDisruptionAlert.builder()
                .route(Route.HC)
                .build();
        when(metraService.getFilteredAlerts()).thenReturn(List.of(alertHC));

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

    @Test
    public void testSendAlerts_twoRecipients_twoEmailAddresses() {
        // arrange
        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.UPNW)
                .header("This train is delayed until further notice")
                .description("We're having some real big problems.")
                .build();
        ServiceDisruptionAlert alert2 = ServiceDisruptionAlert.builder()
                .route(Route.BNSF)
                .header("This train is canceled today!")
                .description("We just don't feel like running it.")
                .build();
        when(metraService.getFilteredAlerts()).thenReturn(List.of(alert1, alert2));

        LocalDate date = LocalDate.of(2025, 9, 30);
        ZonedDateTime now = ZonedDateTime.of(
                date,
                LocalTime.of(12, 10),
                ZoneId.of("America/Chicago")
        );
        when(currentTimeService.nowLocalDate("America/Chicago")).thenReturn(date);
        when(currentTimeService.nowZonedDateTime("America/Chicago")).thenReturn(now);

        User user1 = User.builder()
                .id(14)
                .email("user1email")
                .phoneNumber("+16301231234")
                .build();
        User user2 = User.builder()
                .id(77)
                .email("user2email")
                .phoneNumber("+18881231234")
                .build();
        when(userRepository.findById(user1.getId())).thenReturn(Optional.of(user1));
        when(userRepository.findById(user2.getId())).thenReturn(Optional.of(user2));

        Departure departure1 = Departure.builder()
                .id(6)
                .userId(user1.getId())
                .route(Route.UPNW)
                .time(LocalTime.of(13, 0))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departure2 = Departure.builder()
                .id(8)
                .userId(user2.getId())
                .route(Route.BNSF)
                .time(LocalTime.of(14, 0))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findAll()).thenReturn(List.of(departure1, departure2));
        when(openAIService.alertCurrentlyInactive(any(), any())).thenReturn(false);

        // act
        alertForwardingService.sendAlerts();

        // assert
        verify(userRepository).findById(user1.getId());
        verify(userRepository).findById(user2.getId());
        verify(emailService).send(user1.getEmail(), departure1.getRoute(), alert1.getHeader(), alert1.getDescription());
        verify(emailService).send(user2.getEmail(), departure2.getRoute(), alert2.getHeader(), alert2.getDescription());
    }
}
