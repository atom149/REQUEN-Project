package org.example;

public class ChargePoint {

    private int number;
    private ChargingMode chargingMode;
    private ChargePointStatus status = ChargePointStatus.AVAILABLE;
    private ChargingStation station;

    public ChargePoint(ChargingStation station, int number, ChargingMode mode) {
        this.station = station;
        this.number = number;
        this.chargingMode = mode;
    }

    public int getNumber() {
        return number;
    }

    public ChargingMode getChargingMode() {
        return chargingMode;
    }

    public ChargePointStatus getStatus() {
        return status;
    }

    public ChargingStation getStation() {
        return station;
    }

    public void setStatus(ChargePointStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Charge Point Status must not be null");
        }
        this.status = status;
    }

    public boolean isAvailable() {
        return status == ChargePointStatus.AVAILABLE;
    }
}
