package org.example;

/**
 * Showcases the business logic of the MVP Part1 (Charging Stations, Charge Points, Customers)
 * independently of the step definitions test code.
 */
public class Main {

    public static void main(String[] args) {
        ChargingStationManager stationManager = new ChargingStationManager();
        CustomerManager customerManager = new CustomerManager();

        // ---- US-O1 + US-O2: create 10 Charging Stations with 2 to 5 Charge Points each ----
        title("US-O1 / US-O2: Create 10 Charging Stations with 2 to 5 Charge Points");
        createStation(stationManager, "Vienna-West", "AC", "AC", "DC");
        createStation(stationManager, "Vienna-East", "AC", "DC");
        createStation(stationManager, "Graz-North", "AC", "AC", "DC", "DC");
        createStation(stationManager, "Linz-Center", "AC", "AC", "AC", "DC", "DC");
        createStation(stationManager, "Salzburg-Airport", "DC", "DC");
        createStation(stationManager, "Innsbruck-South", "AC", "AC", "DC");
        createStation(stationManager, "Klagenfurt-Lake", "AC", "DC");
        createStation(stationManager, "St.Poelten-Station", "AC", "AC", "AC", "DC");
        createStation(stationManager, "Bregenz-Harbour", "AC", "DC", "DC");
        createStation(stationManager, "Eisenstadt-Park", "AC", "AC");

        title("US-O2: Charging Station already has 5 Charge Points");
        try {
            stationManager.addChargePoint("Linz-Center", ChargingMode.AC);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        title("US-O1: Station name already used");
        try {
            stationManager.createStation("Vienna-West");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        // ---- US-O13: list of all Charging Stations ----
        title("US-O13: List of all Charging Stations");
        for (ChargingStation station : stationManager.getAllStations()) {
            System.out.println(station.getStationName() + " - "
                    + station.getChargePoints().size() + " Charge Points");
        }

        // ---- US-O14: rename a Charging Station ----
        title("US-O14: Rename Charging Station");
        stationManager.renameStation("Vienna-West", "Vienna-Westbahnhof");
        System.out.println("\"Vienna-West\" renamed to \""
                + stationManager.getStation("Vienna-Westbahnhof").getStationName() + "\"");
        try {
            stationManager.renameStation("Graz-North", "Linz-Center");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        // ---- US-O15: Charge Points of a Charging Station ----
        title("US-O15: Charge Points of \"Graz-North\"");
        for (ChargePoint chargePoint : stationManager.getChargePoints("Graz-North")) {
            System.out.println("Charge Point " + chargePoint.getNumber() + " | "
                    + chargePoint.getChargingMode() + " | " + chargePoint.getStatus().getLabel());
        }

        // ---- US-O3: update Charge Point Status ----
        title("US-O3: Update Charge Point Status");
        stationManager.setChargePointStatus("Graz-North", 1, ChargePointStatus.OUT_OF_ORDER);
        stationManager.setChargePointStatus("Linz-Center", 4, ChargePointStatus.OCCUPIED);
        ChargePoint defective = stationManager.getStation("Graz-North").getChargePoint(1);
        System.out.println("Graz-North, Charge Point 1: " + defective.getStatus().getLabel()
                + " -> available for a Charging Session: " + defective.isAvailable());

        // ---- US-C1: Registration of 5 Customers ----
        title("US-C1: Registration of 5 Customers");
        registerCustomer(customerManager, "Anna Gruber", "anna@example.com");
        registerCustomer(customerManager, "Max Huber", "max@example.com");
        registerCustomer(customerManager, "Lisa Bauer", "lisa@example.com");
        registerCustomer(customerManager, "Paul Wagner", "paul@example.com");
        registerCustomer(customerManager, "Sarah Moser", "sarah@example.com");
        try {
            customerManager.registerCustomer("Anna Schmidt", "anna@example.com");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        // ---- US-O12: list of all Customers ----
        title("US-O12: List of all Customers");
        for (Customer customer : customerManager.getAllCustomers()) {
            System.out.println(customer.getName() + " <" + customer.getEmail() + "> - Balance: EUR "
                    + customer.getBalance());
        }

        // ---- US-O5 / US-C5: Station Status List ----
        title("Station Status List");
        System.out.print(stationManager.getStationStatusList());
    }

    private static void createStation(ChargingStationManager manager, String name, String... modes) {
        manager.createStation(name);
        for (String mode : modes) {
            manager.addChargePoint(name, ChargingMode.valueOf(mode));
        }
        System.out.println("Created " + name + " with " + modes.length + " Charge Points");
    }

    private static void registerCustomer(CustomerManager manager, String name, String email) {
        Customer customer = manager.registerCustomer(name, email);
        System.out.println("Registered " + customer.getName() + " <" + customer.getEmail()
                + "> - Balance: EUR " + customer.getBalance());
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }
}
