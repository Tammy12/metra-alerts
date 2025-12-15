package com.example.metra_alerts.model;

import lombok.Getter;

import java.util.Locale;

@Getter
public enum Route {
    // /gtfs/schedule/routes
    BNSF("BNSF"),
    HC("HC"),
    MDN("MD-N"), //MD-N
    MDW("MD-W"), //MD-W
    ME("ME"),
    RI("RI"),
    UPN("UP-N"), //UP-N
    UPNW("UP-NW"), //UP-NW
    UPW("UP-W"), //UP-W
    SWS("SWS"),
    NCS("NCS")
    ;

    private final String routeId;

    public static Route fromRouteId(String routeId) {
        String routeIdUpperCase = routeId.toUpperCase();
        if (routeIdUpperCase.equals("BNSF")) {
            return BNSF;
        } else if (routeIdUpperCase.equals("HC")) {
            return HC;
        } else if (routeIdUpperCase.equals("MD-N")) {
            return MDN;
        } else if (routeIdUpperCase.equals("MD-W")) {
            return MDW;
        } else if (routeIdUpperCase.equals("ME")) {
            return ME;
        } else if (routeIdUpperCase.equals("RI")) {
            return RI;
        } else if (routeIdUpperCase.equals("UP-N")) {
            return UPN;
        } else if (routeIdUpperCase.equals("UP-NW")) {
            return UPNW;
        } else if (routeIdUpperCase.equals("UP-W")) {
            return UPW;
        } else if (routeIdUpperCase.equals("SWS")) {
            return SWS;
        } else if (routeIdUpperCase.equals("NCS")) {
            return NCS;
        } else {
            return null;
        }
    }

    private Route(String routeId) {
        this.routeId = routeId;
    }
}
