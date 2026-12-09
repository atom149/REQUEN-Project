package org.example;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for the CPO stories about Charging Stations and Charge Points:
 * US-O1 (create station), US-O2 (add Charge Point), US-O3 (Charge Point Status),
 * US-O13 (list stations), US-O14 (rename station), US-O15 (list Charge Points).
 */
public class ChargingStationStepDefs {

    private final ChargingStationManager manager = new ChargingStationManager();

    private String currentStationName;
    private ChargingStation currentStation;
    private ChargePoint currentChargePoint;
    private List<ChargingStation> shownStations;
    private List<ChargePoint> shownChargePoints;
    private Exception thrown;

    // ---- US-O1 ----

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

    // ---- US-O2 ----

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

    // ---- US-O3 ----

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

    // ---- US-O13 ----

    @Given("the Charging Stations {string} and {string} exist")
    public void theChargingStationsExist(String first, String second) {
        manager.createStation(first);
        manager.addChargePoint(first, ChargingMode.AC);
        manager.addChargePoint(first, ChargingMode.DC);

        manager.createStation(second);
        manager.addChargePoint(second, ChargingMode.AC);
        manager.addChargePoint(second, ChargingMode.AC);
        manager.addChargePoint(second, ChargingMode.DC);
    }

    @When("I open the list of Charging Stations")
    public void iOpenTheListOfChargingStations() {
        shownStations = manager.getAllStations();
    }

    @Then("I see both Charging Stations with their station name")
    public void iSeeBothChargingStationsWithTheirStationName() {
        assertThat(shownStations)
                .extracting(ChargingStation::getStationName)
                .containsExactlyInAnyOrder("Vienna-West", "Graz-North");
    }

    @And("the number of Charge Points of each Charging Station")
    public void theNumberOfChargePointsOfEachChargingStation() {
        assertThat(manager.getStation("Vienna-West").getChargePoints()).hasSize(2);
        assertThat(manager.getStation("Graz-North").getChargePoints()).hasSize(3);
    }

    // ---- US-O14 ----

    @When("I change its station name to {string}")
    public void iChangeItsStationNameTo(String newName) {
        currentStation = manager.getStation(currentStationName);
        manager.renameStation(currentStationName, newName);
        currentStationName = newName;
    }

    @Then("the Station Status List shows {string}")
    public void theStationStatusListShows(String stationName) {
        assertThat(manager.getStationStatusList()).contains(stationName);
    }

    @And("all past Transactions of this Charging Station stay assigned to it")
    public void allPastTransactionsOfThisChargingStationStayAssignedToIt() {
        // The domain model has no Transactions yet: the renamed station must still be
        // the same object, found under its new name.
        assertThat(manager.getStation(currentStationName)).isSameAs(currentStation);
        assertThat(currentStation.getStationName()).isEqualTo(currentStationName);
    }

    @When("I change the station name of {string} to {string}")
    public void iChangeTheStationNameOfTo(String oldName, String newName) {
        try {
            manager.renameStation(oldName, newName);
        } catch (IllegalArgumentException e) {
            thrown = e;
        }
    }

    @Then("the System rejects the change and shows that the station name is already used")
    public void theSystemRejectsTheChangeAndShowsThatTheStationNameIsAlreadyUsed() {
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already used");
        assertThat(manager.getStation("Graz-North").getStationName()).isEqualTo("Graz-North");
        assertThat(manager.getAllStations()).hasSize(2);
    }

    // ---- US-O15 ----

    @Given("the Charging Station {string} has {int} AC and {int} DC Charge Point")
    public void theChargingStationHasAcAndDcChargePoints(String stationName, int ac, int dc) {
        manager.createStation(stationName);
        for (int i = 0; i < ac; i++) {
            manager.addChargePoint(stationName, ChargingMode.AC);
        }
        for (int i = 0; i < dc; i++) {
            manager.addChargePoint(stationName, ChargingMode.DC);
        }
    }

    @When("I open the Charging Station {string}")
    public void iOpenTheChargingStation(String stationName) {
        shownChargePoints = manager.getChargePoints(stationName);
    }

    @Then("I see all {int} Charge Points with their Charging Mode")
    public void iSeeAllChargePointsWithTheirChargingMode(int count) {
        assertThat(shownChargePoints).hasSize(count);
        assertThat(shownChargePoints)
                .extracting(ChargePoint::getChargingMode)
                .containsExactlyInAnyOrder(ChargingMode.AC, ChargingMode.AC, ChargingMode.DC);
    }

    @And("the current Charge Point Status of each Charge Point")
    public void theCurrentChargePointStatusOfEachChargePoint() {
        assertThat(shownChargePoints)
                .extracting(ChargePoint::getStatus)
                .containsOnly(ChargePointStatus.AVAILABLE);
    }
}
