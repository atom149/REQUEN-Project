Feature: E1 Manage Charging Stations
  Create, read, update and delete (deactivate) the Charging Stations of the Charging Network.

  Rule: US-O1 Create Charging Station - As a Charge Point Operator (CPO), I want to create new Charging Stations with a unique station name, so that I can manage the growing Charging Network.

    Scenario Outline: Create Charging Station
      Given I am the CPO
      When I create a Charging Station with the unique station name "<station>"
      Then the Charging Station is saved in the Charging Network
      And it appears in the Station Status List

      Examples: 10 Charging Stations of the Charging Network
        | station            |
        | Vienna-West        |
        | Vienna-East        |
        | Graz-North         |
        | Linz-Center        |
        | Salzburg-Airport   |
        | Innsbruck-South    |
        | Klagenfurt-Lake    |
        | St.Poelten-Station |
        | Bregenz-Harbour    |
        | Eisenstadt-Park    |

    Scenario: Station name already used
      Given a Charging Station with the station name "Vienna-West" exists
      When I create another Charging Station with the station name "Vienna-West"
      Then the System rejects it and shows that the station name is already used

  Rule: US-O13 Read Charging Stations - As a Charge Point Operator (CPO), I want to view a list of all Charging Stations with their station name and their Charge Points, so that I always have an overview of the Charging Network.

    Scenario: Open list of Charging Stations
      Given the Charging Stations "Vienna-West" and "Graz-North" exist
      When I open the list of Charging Stations
      Then I see both Charging Stations with their station name
      And the number of Charge Points of each Charging Station

    Scenario: Overview of the whole Charging Network with 10 Charging Stations
      Given the following Charging Stations exist:
        | station            | AC | DC |
        | Vienna-West        | 2  | 1  |
        | Vienna-East        | 1  | 1  |
        | Graz-North         | 2  | 2  |
        | Linz-Center        | 3  | 2  |
        | Salzburg-Airport   | 0  | 2  |
        | Innsbruck-South    | 2  | 1  |
        | Klagenfurt-Lake    | 1  | 1  |
        | St.Poelten-Station | 3  | 1  |
        | Bregenz-Harbour    | 1  | 2  |
        | Eisenstadt-Park    | 2  | 0  |
      When I open the list of Charging Stations
      Then I see 10 Charging Stations with their station name
      And each Charging Station shows its number of Charge Points between 2 and 5

  Rule: US-O14 Update Charging Station - As a Charge Point Operator (CPO), I want to edit the data of an existing Charging Station, such as its station name, so that the data stays correct when a Charging Station changes.

    Scenario: Rename Charging Station
      Given the Charging Station "Vienna-West" exists
      When I change its station name to "Vienna-Westbahnhof"
      Then the Station Status List shows "Vienna-Westbahnhof"
      And all past Transactions of this Charging Station stay assigned to it

    Scenario: New station name already used
      Given the Charging Stations "Vienna-West" and "Graz-North" exist
      When I change the station name of "Graz-North" to "Vienna-West"
      Then the System rejects the change and shows that the station name is already used
