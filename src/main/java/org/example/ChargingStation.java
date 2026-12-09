package org.example;

import java.util.ArrayList;
import java.util.List;

public class ChargingStation {

    public static final int MAX_CHARGE_POINTS = 5;

    private String stationName;
    private List<ChargePoint> chargePoints = new ArrayList<>();

    public ChargingStation(String stationName) {
        this.stationName = stationName;
    }

    public ChargePoint addChargePoint(ChargingMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Charging Mode must not be null");
        }
        if (chargePoints.size() >= MAX_CHARGE_POINTS) {
            throw new IllegalStateException("A Charging Station can have at most "
                    + MAX_CHARGE_POINTS + " Charge Points");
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