package org.example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChargingStationManager {

    private Map<String, ChargingStation> stations = new HashMap<>();

    public ChargingStation createStation(String name) {
        // TODO
        return null;
    }

    public ChargingStation getStation(String name) {
        // TODO
        return null;
    }

    public List<ChargingStation> getAllStations() {
        // TODO
        return null;
    }

    public void renameStation(String oldName, String newName) {
        // TODO
    }

    public ChargePoint addChargePoint(String station, ChargingMode mode) {
        // TODO
        return null;
    }

    public List<ChargePoint> getChargePoints(String station) {
        // TODO
        return null;
    }

    public void setChargePointStatus(String station, int number, ChargePointStatus status) {
        // TODO
    }

    public String getStationStatusList() {
        // TODO
        return null;
    }
}
