Feature: E2 Manage Charge Points
  Create, read, update and delete the Charge Points (2 to 5 per Charging Station, each with a Charging Mode AC/DC)
  and control the Charge Point Status ("Available", "Occupied", "Out of Order").

  Rule: US-O2 Create Charge Point with Charging Mode (AC/DC) - As a Charge Point Operator (CPO), I want to add Charge Points with a Charging Mode (AC or DC) to a Charging Station, so that the System knows which Charge Points exist at each Charging Station.

    Scenario Outline: Add Charge Point
      Given the Charging Station "Vienna-West" exists
      When I add a Charge Point with the Charging Mode "<mode>"
      Then the Charge Point is assigned to "Vienna-West"
      And its Charge Point Status is "Available"

      Examples:
        | mode |
        | AC   |
        | DC   |

    Scenario Outline: Charging Station with 2 to 5 Charge Points
      Given the Charging Station "<station>" exists
      When I add <count> Charge Points with the Charging Mode "<mode>"
      Then the Charging Station "<station>" has <count> Charge Points numbered from 1 to <count>

      Examples:
        | station          | count | mode |
        | Eisenstadt-Park  | 2     | AC   |
        | Innsbruck-South  | 3     | AC   |
        | Graz-North       | 4     | DC   |
        | Linz-Center      | 5     | DC   |

    Scenario: Charging Station already has 5 Charge Points
      Given the Charging Station "Linz-Center" already has 5 Charge Points
      When I try to add another Charge Point with the Charging Mode "AC"
      Then the System rejects it and shows that a Charging Station can have at most 5 Charge Points

  Rule: US-O15 Read Charge Points of a Charging Station - As a Charge Point Operator (CPO), I want to view all Charge Points of a Charging Station with their Charging Mode and Charge Point Status, so that I know the current state of every Charge Point.

    Scenario Outline: Show Charge Points
      Given the Charging Station "<station>" has <ac> AC and <dc> DC Charge Point
      When I open the Charging Station "<station>"
      Then I see all <total> Charge Points with their Charging Mode
      And the current Charge Point Status of each Charge Point

      Examples:
        | station          | ac | dc | total |
        | Vienna-West      | 2  | 1  | 3     |
        | Salzburg-Airport | 0  | 2  | 2     |
        | Linz-Center      | 3  | 2  | 5     |

    Scenario: Show a Charge Point that is "Out of Order"
      Given the Charging Station "Graz-North" has 2 AC and 2 DC Charge Point
      And Charge Point 3 of "Graz-North" has the Charge Point Status "Out of Order"
      When I open the Charging Station "Graz-North"
      Then Charge Point 3 shows the Charge Point Status "Out of Order"
      And all other Charge Points show the Charge Point Status "Available"

  Rule: US-O3 Update Charge Point Status - As a Charge Point Operator (CPO), I want to set a Charge Point to "Out of Order", "Occupied" and back to "Available", so that defective Charge Points cannot be used for a Charging Session.

    Scenario: Mark Charge Point as defective
      Given a Charge Point has the Charge Point Status "Available"
      When I set its Charge Point Status to "Out of Order"
      Then no Customer can start a Charging Session at this Charge Point
      And the Station Status List shows "Out of Order" for it

    Scenario Outline: Change the Charge Point Status
      Given a Charge Point has the Charge Point Status "<from>"
      When I set its Charge Point Status to "<to>"
      Then its Charge Point Status is "<to>"
      And a Charging Session can be started at this Charge Point: "<can start>"

      Examples:
        | from         | to           | can start |
        | Available    | Occupied     | no        |
        | Occupied     | Available    | yes       |
        | Out of Order | Available    | yes       |
        | Occupied     | Out of Order | no        |
