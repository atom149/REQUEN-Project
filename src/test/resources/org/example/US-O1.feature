Feature: As a Charge Point Operator (CPO), I want to create new Charging Stations with a unique station name, so that I can manage the growing Charging Network.

Scenario: Create Charging Station
Given I am the CPO
When I create a Charging Station with the unique station name "Vienna-West"
Then the Charging Station is saved in the Charging Network
And it appears in the Station Status List

Scenario: Station name already used
Given a Charging Station with the station name "Vienna-West" exists
When I create another Charging Station with the station name "Vienna-West"
Then the System rejects it and shows that the station name is already used