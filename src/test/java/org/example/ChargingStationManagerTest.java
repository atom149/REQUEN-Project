package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChargingStationManagerTest {

    private ChargingStationManager manager;

    @BeforeEach
    void setUp() {
        manager = new ChargingStationManager();
    }

    // ---- US-O1 ----

    @Test
    void createStationSavesStationAndListsItInStatusList() {
        ChargingStation station = manager.createStation("Vienna-West");

        assertSame(station, manager.getStation("Vienna-West"));
        assertEquals(1, manager.getAllStations().size());
        assertTrue(manager.getStationStatusList().contains("Vienna-West"));
    }

    @Test
    void createStationRejectsDuplicateName() {
        manager.createStation("Vienna-West");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> manager.createStation("Vienna-West"));

        assertTrue(e.getMessage().contains("already used"));
        assertEquals(1, manager.getAllStations().size());
    }

    @Test
    void createStationRejectsEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> manager.createStation(" "));
        assertThrows(IllegalArgumentException.class, () -> manager.createStation(null));
    }

    // ---- US-O2 ----

    @Test
    void addChargePointAssignsItToStationAsAvailable() {
        manager.createStation("Vienna-West");

        ChargePoint chargePoint = manager.addChargePoint("Vienna-West", ChargingMode.DC);

        assertEquals("Vienna-West", chargePoint.getStation().getStationName());
        assertEquals(ChargingMode.DC, chargePoint.getChargingMode());
        assertEquals(ChargePointStatus.AVAILABLE, chargePoint.getStatus());
        assertTrue(manager.getChargePoints("Vienna-West").contains(chargePoint));
    }

    @Test
    void chargePointsGetConsecutiveNumbers() {
        manager.createStation("Vienna-West");

        ChargePoint first = manager.addChargePoint("Vienna-West", ChargingMode.AC);
        ChargePoint second = manager.addChargePoint("Vienna-West", ChargingMode.DC);

        assertEquals(1, first.getNumber());
        assertEquals(2, second.getNumber());
        assertSame(second, manager.getStation("Vienna-West").getChargePoint(2));
        assertNull(manager.getStation("Vienna-West").getChargePoint(3));
    }

    @Test
    void addChargePointToUnknownStationFails() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.addChargePoint("Nowhere", ChargingMode.AC));
    }

    // ---- US-O3 ----

    @Test
    void outOfOrderChargePointIsNotAvailableAndShownInStatusList() {
        manager.createStation("Vienna-West");
        ChargePoint chargePoint = manager.addChargePoint("Vienna-West", ChargingMode.AC);

        manager.setChargePointStatus("Vienna-West", chargePoint.getNumber(), ChargePointStatus.OUT_OF_ORDER);

        assertFalse(chargePoint.isAvailable());
        assertTrue(manager.getStationStatusList().contains("Charge Point 1 (AC): Out of Order"));
    }

    @Test
    void chargePointCanGoBackToAvailable() {
        manager.createStation("Vienna-West");
        ChargePoint chargePoint = manager.addChargePoint("Vienna-West", ChargingMode.AC);

        manager.setChargePointStatus("Vienna-West", 1, ChargePointStatus.OCCUPIED);
        assertFalse(chargePoint.isAvailable());

        manager.setChargePointStatus("Vienna-West", 1, ChargePointStatus.AVAILABLE);
        assertTrue(chargePoint.isAvailable());
    }

    @Test
    void setStatusOfUnknownChargePointFails() {
        manager.createStation("Vienna-West");

        assertThrows(IllegalArgumentException.class,
                () -> manager.setChargePointStatus("Vienna-West", 1, ChargePointStatus.OUT_OF_ORDER));
    }

    @Test
    void statusFromLabelParsesAllLabels() {
        assertEquals(ChargePointStatus.OUT_OF_ORDER, ChargePointStatus.fromLabel("Out of Order"));
        assertThrows(IllegalArgumentException.class, () -> ChargePointStatus.fromLabel("Broken"));
    }

    // ---- US-O2: 2 to 5 Charge Points per Charging Station ----

    @Test
    void stationAcceptsUpToFiveChargePoints() {
        manager.createStation("Linz-Center");
        for (int i = 0; i < 5; i++) {
            manager.addChargePoint("Linz-Center", ChargingMode.AC);
        }

        assertEquals(5, manager.getChargePoints("Linz-Center").size());
    }

    @Test
    void sixthChargePointIsRejected() {
        manager.createStation("Linz-Center");
        for (int i = 0; i < 5; i++) {
            manager.addChargePoint("Linz-Center", ChargingMode.AC);
        }

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> manager.addChargePoint("Linz-Center", ChargingMode.DC));

        assertTrue(e.getMessage().contains("at most 5"));
        assertEquals(5, manager.getChargePoints("Linz-Center").size());
    }

    // ---- US-O13 ----

    @Test
    void getAllStationsReturnsStationsInCreationOrder() {
        manager.createStation("Vienna-West");
        manager.createStation("Graz-North");
        manager.createStation("Linz-Center");

        assertEquals(3, manager.getAllStations().size());
        assertEquals("Vienna-West", manager.getAllStations().get(0).getStationName());
        assertEquals("Linz-Center", manager.getAllStations().get(2).getStationName());
    }

    @Test
    void getAllStationsIsEmptyWithoutStations() {
        assertTrue(manager.getAllStations().isEmpty());
    }

    // ---- US-O14 ----

    @Test
    void renameStationKeepsSameObjectUnderNewName() {
        ChargingStation station = manager.createStation("Vienna-West");
        manager.addChargePoint("Vienna-West", ChargingMode.AC);

        manager.renameStation("Vienna-West", "Vienna-Westbahnhof");

        assertSame(station, manager.getStation("Vienna-Westbahnhof"));
        assertNull(manager.getStation("Vienna-West"));
        assertEquals("Vienna-Westbahnhof", station.getStationName());
        assertEquals(1, station.getChargePoints().size());
        assertTrue(manager.getStationStatusList().contains("Vienna-Westbahnhof"));
    }

    @Test
    void renameStationRejectsUsedName() {
        manager.createStation("Vienna-West");
        manager.createStation("Graz-North");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> manager.renameStation("Graz-North", "Vienna-West"));

        assertTrue(e.getMessage().contains("already used"));
        assertEquals("Graz-North", manager.getStation("Graz-North").getStationName());
    }

    @Test
    void renameUnknownStationOrToEmptyNameFails() {
        manager.createStation("Vienna-West");

        assertThrows(IllegalArgumentException.class, () -> manager.renameStation("Nowhere", "Somewhere"));
        assertThrows(IllegalArgumentException.class, () -> manager.renameStation("Vienna-West", " "));
    }
}
