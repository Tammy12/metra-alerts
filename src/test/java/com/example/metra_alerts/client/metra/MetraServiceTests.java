package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.*;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Route;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MetraServiceTests {
    @Mock
    private MetraClient metraClient;
    @InjectMocks
    private MetraService metraService;

    @Test
    public void testGetFilteredAlerts_keywordsInHeaderOrDescription_noneFiltered() {
        // arrange
        Translation canceledHeader = Translation.builder()
                .text("Metra Alert MD-N - has been canceled for today")
                .language("en-US").build();
        Translation canceledDesc = Translation.builder()
                .text("The train wont be operating today")
                .language("en-US").build();
        TextContainer canceledHeaderContainer = TextContainer.builder()
                .translation(List.of(canceledHeader)).build();
        TextContainer canceledDescContainer = TextContainer.builder()
                .translation(List.of(canceledDesc)).build();
        InformedEntity canceledEntity = InformedEntity.builder()
                .routeId("MD-N").build();
        Alert canceledAlert = Alert.builder()
                .informedEntity(List.of(canceledEntity))
                .headerText(canceledHeaderContainer)
                .descriptionText(canceledDescContainer).build();
        MetraAlert canceled = MetraAlert.builder()
                .alert(canceledAlert).build();

        Translation delayedHeader = Translation.builder()
                .text("MDN Train #2113 Delayed")
                .language("en").build();
        Translation delayedDesc = Translation.builder()
                .text("MDN train #2113 scheduled to arrive Fox Lake at 12:15 PM, may be operating 15 to 20 minutes behind schedule, due to track construction. Visit metratracker.com for the location of your train.")
                .language("en").build();
        TextContainer delayedHeaderContainer = TextContainer.builder()
                .translation(List.of(delayedHeader)).build();
        TextContainer delayedDescContainer = TextContainer.builder()
                .translation(List.of(delayedDesc)).build();
        InformedEntity delayedEntity = InformedEntity.builder()
                .routeId("MD-N").build();
        Alert delayedAlert = Alert.builder()
                .informedEntity(List.of(delayedEntity))
                .headerText(delayedHeaderContainer)
                .descriptionText(delayedDescContainer).build();
        MetraAlert delayed = MetraAlert.builder()
                .alert(delayedAlert).build();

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
        MetraAlert notOperate = MetraAlert.builder()
                .alert(notOperateAlert).build();

        Translation behindScheduleHeader = Translation.builder()
                .text("MED 8334 On The Move")
                .language("en").build();
        Translation behindScheduleDesc = Translation.builder()
                .text("MED #8334 scheduled to arrive Millenium Station at 10:16 P.M. is currently on the move and operating 35 to 40 minutes behind schedule due to an earlier gate malfunction.")
                .language("en").build();
        TextContainer behindScheduleHeaderContainer = TextContainer.builder()
                .translation(List.of(behindScheduleHeader)).build();
        TextContainer behindScheduleDescContainer = TextContainer.builder()
                .translation(List.of(behindScheduleDesc)).build();
        InformedEntity behindScheduleEntity = InformedEntity.builder()
                .routeId("MD-W").build();
        Alert behindScheduleAlert = Alert.builder()
                .informedEntity(List.of(behindScheduleEntity))
                .headerText(behindScheduleHeaderContainer)
                .descriptionText(behindScheduleDescContainer).build();
        MetraAlert behindSchedule = MetraAlert.builder()
                .alert(behindScheduleAlert).build();

        when(metraClient.getMetraAlerts()).thenReturn(List.of(canceled, delayed, notOperate, behindSchedule));

        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.MDN)
                .header("Metra Alert MD-N - has been canceled for today")
                .description("The train wont be operating today")
                .build();
        ServiceDisruptionAlert alert2 = ServiceDisruptionAlert.builder()
                .route(Route.MDN)
                .header("MDN Train #2113 Delayed")
                .description("MDN train #2113 scheduled to arrive Fox Lake at 12:15 PM, may be operating 15 to 20 minutes behind schedule, due to track construction. Visit metratracker.com for the location of your train.")
                .build();
        ServiceDisruptionAlert alert3 = ServiceDisruptionAlert.builder()
                .route(Route.UPN)
                .header("UPN 390 Will Not Operate")
                .description("Train 390, scheduled to depart Waukegan at 5:35 a.m., will not operate due to positive train control issues. Train 304, scheduled to depart Waukegan at 6:05 a.m., will accommodate all passengers to Chicago.")
                .build();
        ServiceDisruptionAlert alert4 = ServiceDisruptionAlert.builder()
                .route(Route.MDW)
                .header("MED 8334 On The Move")
                .description("MED #8334 scheduled to arrive Millenium Station at 10:16 P.M. is currently on the move and operating 35 to 40 minutes behind schedule due to an earlier gate malfunction.")
                .build();

        // act
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result.size()).isEqualTo(4);
        assertThat(result).contains(alert1);
        assertThat(result).contains(alert2);
        assertThat(result).contains(alert3);
        assertThat(result).contains(alert4);
    }

    @Test
    public void testGetFilteredAlerts_noKeywords_allFiltered() {
        // arrange
        Translation elevatorHeader = Translation.builder()
                .text("Metra Alert ME - Michigan and Randolph Elevator Out of Service")
                .language("en-US").build();
        Translation elevatorDesc = Translation.builder()
                .text("<p>The Michigan Avenue elevator located on the southwest corner of Michigan and Randolph is permanently out of service. Customers can use the South Water elevator, 225 N Michigan Avenue,&nbsp;or McCormick Place as an alternate boarding station.&nbsp;</p>")
                .language("en-US").build();
        TextContainer elevatorHeaderContainer = TextContainer.builder()
                .translation(List.of(elevatorHeader)).build();
        TextContainer elevatorDescContainer = TextContainer.builder()
                .translation(List.of(elevatorDesc)).build();
        InformedEntity elevatorEntity = InformedEntity.builder()
                .routeId("ME").build();
        Alert elevatorAlert = Alert.builder()
                .informedEntity(List.of(elevatorEntity))
                .headerText(elevatorHeaderContainer)
                .descriptionText(elevatorDescContainer).build();
        MetraAlert elevator = MetraAlert.builder()
                .alert(elevatorAlert).build();

        Translation groundHeader = Translation.builder()
                .text("All Inbound trains will ground load at 111th, 107th, 103rd, 95th, 91st, 87th, 83rd, 79th, and 75th Street")
                .language("en").build();
        Translation groundDesc = Translation.builder()
                .text("All Inbound trains will ground load at 111, 107, 103, 95, 91, 87, 83, 79, and 75 Street. Do not operate chains or gates, follow train crew's instructions after the train stops. Stations will not be ADA accessible.")
                .language("en").build();
        TextContainer groundHeaderContainer = TextContainer.builder()
                .translation(List.of(groundHeader)).build();
        TextContainer groundDescContainer = TextContainer.builder()
                .translation(List.of(groundDesc)).build();
        InformedEntity groundEntity = InformedEntity.builder()
                .routeId("ME").build();
        Alert groundAlert = Alert.builder()
                .informedEntity(List.of(groundEntity))
                .headerText(groundHeaderContainer)
                .descriptionText(groundDescContainer).build();
        MetraAlert ground = MetraAlert.builder()
                .alert(groundAlert).build();

        when(metraClient.getMetraAlerts()).thenReturn(List.of(elevator, ground));

        // act
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result.size()).isEqualTo(0);
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetFilteredAlerts_multipleInformedEntities_multipleCanceledOrDelayedFilteredAlertsCreated() {
        // arrange
        Translation header = Translation.builder()
                .text("MDN Train #2113 Delayed")
                .language("en").build();
        Translation desc = Translation.builder()
                .text("MDN train #2113 scheduled to arrive Fox Lake at 12:15 PM, may be operating 15 to 20 minutes behind schedule, due to track construction. Visit metratracker.com for the location of your train.")
                .language("en").build();
        TextContainer headerContainer = TextContainer.builder()
                .translation(List.of(header)).build();
        TextContainer descContainer = TextContainer.builder()
                .translation(List.of(desc)).build();
        InformedEntity entity1 = InformedEntity.builder()
                .routeId("MD-N").build();
        InformedEntity entity2 = InformedEntity.builder()
                .routeId("UP-N").build();
        Alert alert = Alert.builder()
                .informedEntity(List.of(entity1, entity2))
                .headerText(headerContainer)
                .descriptionText(descContainer).build();
        MetraAlert delayed = MetraAlert.builder()
                .alert(alert).build();
        when(metraClient.getMetraAlerts()).thenReturn(List.of(delayed));

        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.MDN)
                .header("MDN Train #2113 Delayed")
                .description("MDN train #2113 scheduled to arrive Fox Lake at 12:15 PM, may be operating 15 to 20 minutes behind schedule, due to track construction. Visit metratracker.com for the location of your train.")
                .build();
        ServiceDisruptionAlert alert2 = ServiceDisruptionAlert.builder()
                .route(Route.UPN)
                .header("MDN Train #2113 Delayed")
                .description("MDN train #2113 scheduled to arrive Fox Lake at 12:15 PM, may be operating 15 to 20 minutes behind schedule, due to track construction. Visit metratracker.com for the location of your train.")
                .build();

        // act
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result.size()).isEqualTo(2);
        assertThat(result).contains(alert1);
        assertThat(result).contains(alert2);
    }

    @Test
    public void testGetFilteredAlerts_noInformedEntity_alertCreatedWithNullRoute() {
        // act
        Translation header = Translation.builder()
                .text("Electrical Problem Train Delays")
                .language("en").build();
        Translation desc = Translation.builder()
                .text("All trains are currently delayed")
                .language("en").build();
        TextContainer headerContainer = TextContainer.builder()
                .translation(List.of(header)).build();
        TextContainer descContainer = TextContainer.builder()
                .translation(List.of(desc)).build();
        Alert alert = Alert.builder()
                .informedEntity(null)
                .headerText(headerContainer)
                .descriptionText(descContainer).build();
        MetraAlert delayed = MetraAlert.builder()
                .alert(alert).build();
        when(metraClient.getMetraAlerts()).thenReturn(List.of(delayed));

        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .header("Electrical Problem Train Delays")
                .description("All trains are currently delayed")
                .build();

        // arrange
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result).containsOnly(alert1);
    }

    @Test
    public void testGetFilteredAlerts_nullHeaderText_alertCreated() {
        // arrange
        Translation description = Translation.builder()
                .text("Train 327, scheduled to arrive Waukegan at 12:54 p.m., is on the move and operating 17 to 22 minutes behind schedule due to police activity.")
                .language("en").build();
        TextContainer descContainer = TextContainer.builder()
                .translation(List.of(description)).build();
        InformedEntity entity = InformedEntity.builder()
                .routeId("UP-N").build();
        Alert alert = Alert.builder()
                .informedEntity(List.of(entity))
                .descriptionText(descContainer)
                .build();
        MetraAlert delayed = MetraAlert.builder()
                .alert(alert).build();
        when(metraClient.getMetraAlerts()).thenReturn(List.of(delayed));

        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.UPN)
                .header(null)
                .description("Train 327, scheduled to arrive Waukegan at 12:54 p.m., is on the move and operating 17 to 22 minutes behind schedule due to police activity.")
                .build();

        // act
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result).containsOnly(alert1);
    }

    @Test
    public void testGetFilteredAlerts_nullDescriptionText_alertCreated() {
        // arrange
        Translation header = Translation.builder()
                .text("UPN 327 Delayed")
                .language("en").build();
        TextContainer headerContainer = TextContainer.builder()
                .translation(List.of(header)).build();
        TextContainer descContainer = null;
        InformedEntity entity = InformedEntity.builder()
                .routeId("UP-N").build();
        Alert alert = Alert.builder()
                .informedEntity(List.of(entity))
                .headerText(headerContainer)
                .descriptionText(descContainer).build();
        MetraAlert delayed = MetraAlert.builder()
                .alert(alert).build();
        when(metraClient.getMetraAlerts()).thenReturn(List.of(delayed));

        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.UPN)
                .header("UPN 327 Delayed").build();

        // act
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result).containsOnly(alert1);

    }

    @Test
    public void testGetFilteredAlerts_languageEnOrEnUS_createsSameAlert() {
        // arrange
        Translation enHeader = Translation.builder()
                .text("UPN 390 Will Not Operate")
                .language("en").build();
        Translation enDesc = Translation.builder()
                .text("Train 390, scheduled to depart Waukegan at 5:35 a.m., will not operate due to positive train control issues. Train 304, scheduled to depart Waukegan at 6:05 a.m., will accommodate all passengers to Chicago.")
                .language("en").build();
        TextContainer enHeaderContainer = TextContainer.builder()
                .translation(List.of(enHeader)).build();
        TextContainer enDescContainer = TextContainer.builder()
                .translation(List.of(enDesc)).build();
        InformedEntity enEntity = InformedEntity.builder()
                .routeId("UP-N").build();
        Alert enAlert = Alert.builder()
                .informedEntity(List.of(enEntity))
                .headerText(enHeaderContainer)
                .descriptionText(enDescContainer).build();
        MetraAlert en = MetraAlert.builder()
                .alert(enAlert).build();

        Translation enUsHeader = Translation.builder()
                .text("UPN 390 Will Not Operate")
                .language("en-US").build();
        Translation enUsDesc = Translation.builder()
                .text("Train 390, scheduled to depart Waukegan at 5:35 a.m., will not operate due to positive train control issues. Train 304, scheduled to depart Waukegan at 6:05 a.m., will accommodate all passengers to Chicago.")
                .language("en-US").build();
        TextContainer enUsHeaderContainer = TextContainer.builder()
                .translation(List.of(enUsHeader)).build();
        TextContainer enUsDescContainer = TextContainer.builder()
                .translation(List.of(enUsDesc)).build();
        InformedEntity enUsEntity = InformedEntity.builder()
                .routeId("UP-N").build();
        Alert enUsAlert = Alert.builder()
                .informedEntity(List.of(enUsEntity))
                .headerText(enUsHeaderContainer)
                .descriptionText(enUsDescContainer).build();
        MetraAlert enUs = MetraAlert.builder()
                .alert(enUsAlert).build();

        when(metraClient.getMetraAlerts()).thenReturn(List.of(en, enUs));

        ServiceDisruptionAlert alert1 = ServiceDisruptionAlert.builder()
                .route(Route.UPN)
                .header("UPN 390 Will Not Operate")
                .description("Train 390, scheduled to depart Waukegan at 5:35 a.m., will not operate due to positive train control issues. Train 304, scheduled to depart Waukegan at 6:05 a.m., will accommodate all passengers to Chicago.")
                .build();

        // act
        List<ServiceDisruptionAlert> result = metraService.getFilteredAlerts();

        // assert
        assertThat(result.size()).isEqualTo(2);
        assertThat(result).containsOnly(alert1);
    }
}
