package org.example;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    private Map<String, Integer> expectedChargePoints;
    private int expectedAc;
    private int expectedDc;
    private int checkedChargePointNumber;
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
        createStationWithChargePoints(stationName, ac, dc);
        expectedAc = ac;
        expectedDc = dc;
    }

    @And("Charge Point {int} of {string} has the Charge Point Status {string}")
    public void chargePointOfHasTheChargePointStatus(int number, String stationName, String status) {
        manager.setChargePointStatus(stationName, number, ChargePointStatus.fromLabel(status));
    }

    @When("I open the Charging Station {string}")
    public void iOpenTheChargingStation(String stationName) {
        shownChargePoints = manager.getChargePoints(stationName);
    }

    @Then("I see all {int} Charge Points with their Charging Mode")
    public void iSeeAllChargePointsWithTheirChargingMode(int count) {
        assertThat(shownChargePoints).hasSize(count);
        assertThat(shownChargePoints).filteredOn(cp -> cp.getChargingMode() == ChargingMode.AC).hasSize(expectedAc);
        assertThat(shownChargePoints).filteredOn(cp -> cp.getChargingMode() == ChargingMode.DC).hasSize(expectedDc);
    }

    @And("the current Charge Point Status of each Charge Point")
    public void theCurrentChargePointStatusOfEachChargePoint() {
        assertThat(shownChargePoints)
                .extracting(ChargePoint::getStatus)
                .containsOnly(ChargePointStatus.AVAILABLE);
    }

    @Then("Charge Point {int} shows the Charge Point Status {string}")
    public void chargePointShowsTheChargePointStatus(int number, String status) {
        checkedChargePointNumber = number;
        assertThat(shownChargePoints)
                .filteredOn(cp -> cp.getNumber() == number)
                .singleElement()
                .extracting(ChargePoint::getStatus)
                .isEqualTo(ChargePointStatus.fromLabel(status));
    }

    @And("all other Charge Points show the Charge Point Status {string}")
    public void allOtherChargePointsShowTheChargePointStatus(String status) {
        assertThat(shownChargePoints)
                .filteredOn(cp -> cp.getNumber() != checkedChargePointNumber)
                .hasSize(shownChargePoints.size() - 1)
                .extracting(ChargePoint::getStatus)
                .containsOnly(ChargePointStatus.fromLabel(status));
    }

    // ---- US-O13: 10 Charging Stations ----

    @Given("the following Charging Stations exist:")
    public void theFollowingChargingStationsExist(List<Map<String, String>> rows) {
        expectedChargePoints = new LinkedHashMap<>();
        for (Map<String, String> row : rows) {
            int ac = Integer.parseInt(row.get("AC"));
            int dc = Integer.parseInt(row.get("DC"));
            createStationWithChargePoints(row.get("station"), ac, dc);
            expectedChargePoints.put(row.get("station"), ac + dc);
        }
    }

    @Then("I see {int} Charging Stations with their station name")
    public void iSeeChargingStationsWithTheirStationName(int count) {
        assertThat(shownStations).hasSize(count);
        assertThat(shownStations)
                .extracting(ChargingStation::getStationName)
                .containsExactlyElementsOf(expectedChargePoints.keySet());
    }

    @And("each Charging Station shows its number of Charge Points between {int} and {int}")
    public void eachChargingStationShowsItsNumberOfChargePointsBetween(int min, int max) {
        for (ChargingStation station : shownStations) {
            int count = station.getChargePoints().size();
            assertThat(count).isEqualTo(expectedChargePoints.get(station.getStationName()));
            assertThat(count).isBetween(min, max);
        }
    }

    // ---- US-O2: 2 to 5 Charge Points per Charging Station ----

    @When("I add {int} Charge Points with the Charging Mode {string}")
    public void iAddChargePointsWithTheChargingMode(int count, String mode) {
        for (int i = 0; i < count; i++) {
            manager.addChargePoint(currentStationName, ChargingMode.valueOf(mode));
        }
    }

    @Then("the Charging Station {string} has {int} Charge Points numbered from 1 to {int}")
    public void theChargingStationHasChargePointsNumberedFromTo(String stationName, int count, int last) {
        List<ChargePoint> chargePoints = manager.getChargePoints(stationName);
        assertThat(chargePoints).hasSize(count);
        for (int number = 1; number <= last; number++) {
            assertThat(manager.getStation(stationName).getChargePoint(number)).isNotNull();
        }
    }

    @Given("the Charging Station {string} already has {int} Charge Points")
    public void theChargingStationAlreadyHasChargePoints(String stationName, int count) {
        currentStationName = stationName;
        createStationWithChargePoints(stationName, count, 0);
    }

    @When("I try to add another Charge Point with the Charging Mode {string}")
    public void iTryToAddAnotherChargePointWithTheChargingMode(String mode) {
        try {
            manager.addChargePoint(currentStationName, ChargingMode.valueOf(mode));
        } catch (IllegalStateException e) {
            thrown = e;
        }
    }

    @Then("the System rejects it and shows that a Charging Station can have at most {int} Charge Points")
    public void theSystemRejectsItAndShowsThatAChargingStationCanHaveAtMostChargePoints(int max) {
        assertThat(thrown).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at most " + max);
        assertThat(manager.getChargePoints(currentStationName)).hasSize(max);
    }

    // ---- US-O3: change the Charge Point Status ----

    @And("a Charging Session can be started at this Charge Point: {string}")
    public void aChargingSessionCanBeStartedAtThisChargePoint(String canStart) {
        assertThat(currentChargePoint.isAvailable()).isEqualTo("yes".equals(canStart));
    }

    // ---- Helper ----

    private void createStationWithChargePoints(String stationName, int ac, int dc) {
        manager.createStation(stationName);
        for (int i = 0; i < ac; i++) {
            manager.addChargePoint(stationName, ChargingMode.AC);
        }
        for (int i = 0; i < dc; i++) {
            manager.addChargePoint(stationName, ChargingMode.DC);
        }
    }
}
