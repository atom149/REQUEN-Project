Feature: As a Charge Point Operator (CPO), I want to view all Charge Points of a Charging Station with their Charging Mode and Charge Point Status, so that I know the current state of every Charge Point.

Scenario: Show Charge Points
Given the Charging Station "Vienna-West" has 2 AC and 1 DC Charge Point
When I open the Charging Station "Vienna-West"
Then I see all 3 Charge Points with their Charging Mode
And the current Charge Point Status of each Charge Point
