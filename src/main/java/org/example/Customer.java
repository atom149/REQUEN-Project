package org.example;

import java.math.BigDecimal;

public class Customer {

    private String name;
    private String email;
    private BigDecimal balance = new BigDecimal("0.00");

    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
