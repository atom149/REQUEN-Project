Feature: As a Charge Point Operator (CPO), I want to add Charge Points with a Charging Mode (AC or DC) to a Charging Station, so that the System knows which Charge Points exist at each Charging Station.

Scenario: Add Charge Point
Given the Charging Station "Vienna-West" exists
When I add a Charge Point with the Charging Mode "DC"
Then the Charge Point is assigned to "Vienna-West"
And its Charge Point Status is "Available"
