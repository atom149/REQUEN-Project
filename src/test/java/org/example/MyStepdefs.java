package org.example;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class MyStepdefs {

    @Given("I am the CPO")
    public void iAmTheCPO() {
        // Testlogik einfügen
    }

    @When("I create a Charging Station with the unique station name {string}")
    public void iCreateAChargingStationWithTheUniqueStationName(String stationName) {
        // Testlogik einfügen
    }

    @Then("the Charging Station is saved in the Charging Network")
    public void theChargingStationIsSavedInTheChargingNetwork() {
        // Assertion einfügen
    }

    @And("it appears in the Station Status List")
    public void itAppearsInTheStationStatusList() {
        // Assertion einfügen
    }

    @Given("a Charging Station with the station name {string} exists")
    public void aChargingStationWithTheStationNameExists(String stationName) {
        // Testlogik einfügen
    }

    @When("I create another Charging Station with the station name {string}")
    public void iCreateAnotherChargingStationWithTheStationName(String stationName) {
        // Testlogik einfügen
    }

    @Then("the System rejects it and shows that the station name is already used")
    public void theSystemRejectsItAndShowsThatTheStationNameIsAlreadyUsed() {
        // Assertion einfügen
    }
}