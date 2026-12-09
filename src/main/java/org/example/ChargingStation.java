package org.example;

import java.util.ArrayList;
import java.util.List;

public class ChargingStation {

    private String stationName;
    private List<ChargePoint> chargePoints = new ArrayList<>();

    public ChargingStation(String stationName) {
        this.stationName = stationName;
    }

    public ChargePoint addChargePoint(ChargingMode mode) {
        // TODO
        return null;
    }

    public ChargePoint getChargePoint(int number) {
        // TODO
        return null;
    }

    public List<ChargePoint> getChargePoints() {
        return chargePoints;
    }

    public String getStationName() {
        return stationName;
    }

    public void rename(String newName) {
        // TODO
    }
}
