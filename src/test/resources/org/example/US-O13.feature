Feature: As a Charge Point Operator (CPO), I want to view a list of all Charging Stations with their station name and their Charge Points, so that I always have an overview of the Charging Network.

Scenario: Open list of Charging Stations
Given the Charging Stations "Vienna-West" and "Graz-North" exist
When I open the list of Charging Stations
Then I see both Charging Stations with their station name
And the number of Charge Points of each Charging Station
