package org.example;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

/** Step definitions for US-01 (create station), US-02 (add Charge Point), US-03 (Charge Point Status). */
public class ChargingStationStepDefs {

    private final ChargingStationManager manager = new ChargingStationManager();

    private String currentStationName;
    private ChargePoint currentChargePoint;
    private Exception thrown;

    // ---- US-01 ----

    @Given("I am the CPO")
    public void iAmTheCPO() {
        // the CPO is the only actor of the manager, nothing to set up
    }

    @When("I create a Charging Station with the unique station name {string}")
    public void iCreateAChargingStationWithTheUniqueStationName(String stationName) {
        currentStationName = stationName;
        manager.createStation(stationName);
    }

    @Then("the Charging Station is saved in the Charging Network")
    public void theChargingStationIsSavedInTheChargingNetwork() {
        ChargingStation station = manager.getStation(currentStationName);
        assertThat(station).isNotNull();
        assertThat(station.getStationName()).isEqualTo(currentStationName);
        assertThat(manager.getAllStations()).contains(station);
    }

    @And("it appears in the Station Status List")
    public void itAppearsInTheStationStatusList() {
        assertThat(manager.getStationStatusList()).contains(currentStationName);
    }

    @Given("a Charging Station with the station name {string} exists")
    public void aChargingStationWithTheStationNameExists(String stationName) {
        currentStationName = stationName;
        manager.createStation(stationName);
    }

    @When("I create another Charging Station with the station name {string}")
    public void iCreateAnotherChargingStationWithTheStationName(String stationName) {
        try {
            manager.createStation(stationName);
        } catch (IllegalArgumentException e) {
            thrown = e;
        }
    }

    @Then("the System rejects it and shows that the station name is already used")
    public void theSystemRejectsItAndShowsThatTheStationNameIsAlreadyUsed() {
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already used");
        assertThat(manager.getAllStations()).hasSize(1);
    }

    // ---- US-02 ----

    @Given("the Charging Station {string} exists")
    public void theChargingStationExists(String stationName) {
        currentStationName = stationName;
        manager.createStation(stationName);
    }

    @When("I add a Charge Point with the Charging Mode {string}")
    public void iAddAChargePointWithTheChargingMode(String mode) {
        currentChargePoint = manager.addChargePoint(currentStationName, ChargingMode.valueOf(mode));
    }

    @Then("the Charge Point is assigned to {string}")
    public void theChargePointIsAssignedTo(String stationName) {
        assertThat(currentChargePoint).isNotNull();
        assertThat(currentChargePoint.getStation().getStationName()).isEqualTo(stationName);
        assertThat(manager.getChargePoints(stationName)).contains(currentChargePoint);
    }

    @And("its Charge Point Status is {string}")
    public void itsChargePointStatusIs(String status) {
        assertThat(currentChargePoint.getStatus()).isEqualTo(ChargePointStatus.fromLabel(status));
    }

    // ---- US-03 ----

    @Given("a Charge Point has the Charge Point Status {string}")
    public void aChargePointHasTheChargePointStatus(String status) {
        currentStationName = "Vienna-West";
        manager.createStation(currentStationName);
        currentChargePoint = manager.addChargePoint(currentStationName, ChargingMode.AC);
        manager.setChargePointStatus(currentStationName, currentChargePoint.getNumber(),
                ChargePointStatus.fromLabel(status));
        assertThat(currentChargePoint.getStatus()).isEqualTo(ChargePointStatus.fromLabel(status));
    }

    @When("I set its Charge Point Status to {string}")
    public void iSetItsChargePointStatusTo(String status) {
        manager.setChargePointStatus(currentStationName, currentChargePoint.getNumber(),
                ChargePointStatus.fromLabel(status));
    }

    @Then("no Customer can start a Charging Session at this Charge Point")
    public void noCustomerCanStartAChargingSessionAtThisChargePoint() {
        assertThat(currentChargePoint.isAvailable()).isFalse();
    }

    @And("the Station Status List shows {string} for it")
    public void theStationStatusListShowsForIt(String status) {
        String expectedLine = "  Charge Point " + currentChargePoint.getNumber()
                + " (" + currentChargePoint.getChargingMode() + "): " + status;
        assertThat(manager.getStationStatusList()).contains(expectedLine);
    }
}
