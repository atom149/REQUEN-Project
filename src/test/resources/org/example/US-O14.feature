Feature: As a Charge Point Operator (CPO), I want to edit the data of an existing Charging Station, such as its station name, so that the data stays correct when a Charging Station changes.

Scenario: Rename Charging Station
Given the Charging Station "Vienna-West" exists
When I change its station name to "Vienna-Westbahnhof"
Then the Station Status List shows "Vienna-Westbahnhof"
And all past Transactions of this Charging Station stay assigned to it

Scenario: New station name already used
Given the Charging Stations "Vienna-West" and "Graz-North" exist
When I change the station name of "Graz-North" to "Vienna-West"
Then the System rejects the change and shows that the station name is already used
