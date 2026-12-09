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
        if (mode == null) {
            throw new IllegalArgumentException("Charging Mode must not be null");
        }
        ChargePoint chargePoint = new ChargePoint(this, chargePoints.size() + 1, mode);
        chargePoints.add(chargePoint);
        return chargePoint;
    }

    public ChargePoint getChargePoint(int number) {
        for (ChargePoint chargePoint : chargePoints) {
            if (chargePoint.getNumber() == number) {
                return chargePoint;
            }
        }
        return null;
    }

    public List<ChargePoint> getChargePoints() {
        return chargePoints;
    }

    public String getStationName() {
        return stationName;
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Station name must not be empty");
        }
        this.stationName = newName;
    }
}