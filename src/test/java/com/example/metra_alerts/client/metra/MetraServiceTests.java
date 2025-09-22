package com.example.metra_alerts.client.metra;

import com.example.metra_alerts.client.metra.model.*;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.Type;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MetraServiceTests {
    @Mock
    private MetraClient metraClient;
    @InjectMocks
    private MetraService metraService;

    public void testGetAlerts_keepAllAlerts_noneFiltered() {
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

        when(metraClient.getAllAlerts()).thenReturn(List.of(canceled, delayed, notOperate, behindSchedule));

        ServiceDisruptionAlert canceledAlert = ServiceDisruptionAlert.builder()
                .route(Route.MDN)
                .type(Type.CANCELED)

        // act
        List<ServiceDisruptionAlert> result = metraService.getAlerts();

        // assert
        verify(result.size()).equals(4);
    }

    public void testGetAlerts_multipleInformedEntities_multipleCanceledOrDelayedAlertsCreated() {}

    public void testGetAlerts_noRouteId_alertCreatedForEveryRoute() {}
}
