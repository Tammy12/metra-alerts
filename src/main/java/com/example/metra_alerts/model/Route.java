package com.example.metra_alerts.model;

public enum Route {
    // /gtfs/schedule/routes
    BNSF("BNSF"),
    HC("HC"),
    MDN("MD-N"), //MD-N
    MDW("MDW"), //MD-W
    ME("ME"),
    RI("RI"),
    UPN("UP-N"), //UP-N
    UPNW("UP-NW"), //UP-NW
    UPW("UP-W") //UP-W
    ;

    public final String routeId;

    private Route(String routeId) {
        this.routeId = routeId;
    }
}
