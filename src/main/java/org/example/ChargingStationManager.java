package org.example;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChargingStationManager {

    private Map<String, ChargingStation> stations = new LinkedHashMap<>();

    public ChargingStation createStation(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Station name must not be empty");
        }
        if (stations.containsKey(name)) {
            throw new IllegalArgumentException("Station name already used: " + name);
        }
        ChargingStation station = new ChargingStation(name);
        stations.put(name, station);
        return station;
    }

    public ChargingStation getStation(String name) {
        return stations.get(name);
    }

    public List<ChargingStation> getAllStations() {
        return new ArrayList<>(stations.values());
    }

    public void renameStation(String oldName, String newName) {
        ChargingStation station = requireStation(oldName);
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Station name must not be empty");
        }
        if (newName.equals(oldName)) {
            return;
        }
        if (stations.containsKey(newName)) {
            throw new IllegalArgumentException("Station name already used: " + newName);
        }
        stations.remove(oldName);
        station.rename(newName);
        stations.put(newName, station);
    }

    public ChargePoint addChargePoint(String station, ChargingMode mode) {
        return requireStation(station).addChargePoint(mode);
    }

    public List<ChargePoint> getChargePoints(String station) {
        return requireStation(station).getChargePoints();
    }

    public void setChargePointStatus(String station, int number, ChargePointStatus status) {
        ChargePoint chargePoint = requireStation(station).getChargePoint(number);
        if (chargePoint == null) {
            throw new IllegalArgumentException("Unknown Charge Point " + number + " at " + station);
        }
        chargePoint.setStatus(status);
    }

    public String getStationStatusList() {
        StringBuilder list = new StringBuilder();
        for (ChargingStation station : stations.values()) {
            list.append(station.getStationName()).append('\n');
            for (ChargePoint chargePoint : station.getChargePoints()) {
                list.append("  Charge Point ").append(chargePoint.getNumber())
                        .append(" (").append(chargePoint.getChargingMode()).append("): ")
                        .append(chargePoint.getStatus().getLabel()).append('\n');
            }
        }
        return list.toString();
    }

    private ChargingStation requireStation(String name) {
        ChargingStation station = stations.get(name);
        if (station == null) {
            throw new IllegalArgumentException("Unknown Charging Station: " + name);
        }
        return station;
    }
}