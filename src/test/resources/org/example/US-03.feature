Feature: As a Charge Point Operator (CPO), I want to set a Charge Point to "Out of Order", "Occupied" and back to "Available", so that defective Charge Points cannot be used for a Charging Session.

Scenario: Mark Charge Point as defective
Given a Charge Point has the Charge Point Status "Available"
When I set its Charge Point Status to "Out of Order"
Then no Customer can start a Charging Session at this Charge Point
And the Station Status List shows "Out of Order" for it
