package org.example;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomerManager {

    private Map<String, Customer> customers = new LinkedHashMap<>();

    public Customer registerCustomer(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail address must not be empty");
        }
        if (customers.containsKey(email)) {
            throw new IllegalArgumentException("E-mail address already registered: " + email);
        }
        Customer customer = new Customer(name, email);
        customers.put(email, customer);
        return customer;
    }

    public Customer getCustomer(String email) {
        return customers.get(email);
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }
}