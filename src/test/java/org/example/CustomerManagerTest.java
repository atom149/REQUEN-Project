package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CustomerManagerTest {

    private CustomerManager manager;

    @BeforeEach
    void setUp() {
        manager = new CustomerManager();
    }

    // ---- US-C1 ----

    @Test
    void registerCustomerCreatesAccountWithZeroBalance() {
        Customer customer = manager.registerCustomer("Anna Gruber", "anna@example.com");

        assertEquals("Anna Gruber", customer.getName());
        assertEquals("anna@example.com", customer.getEmail());
        assertEquals(0, customer.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals("0.00", customer.getBalance().toPlainString());
    }

    @Test
    void registerCustomerRejectsUsedEmail() {
        manager.registerCustomer("Anna Gruber", "anna@example.com");

        assertThrows(IllegalArgumentException.class,
                () -> manager.registerCustomer("Anna Schmidt", "anna@example.com"));
        assertEquals(1, manager.getAllCustomers().size());
        assertEquals("Anna Gruber", manager.getCustomer("anna@example.com").getName());
    }

    @Test
    void registerCustomerRejectsEmptyNameOrEmail() {
        assertThrows(IllegalArgumentException.class, () -> manager.registerCustomer(" ", "anna@example.com"));
        assertThrows(IllegalArgumentException.class, () -> manager.registerCustomer("Anna Gruber", null));
        assertTrue(manager.getAllCustomers().isEmpty());
    }

    // ---- US-O12 ----

    @Test
    void getAllCustomersReturnsFiveRegisteredCustomers() {
        manager.registerCustomer("Anna Gruber", "anna@example.com");
        manager.registerCustomer("Max Huber", "max@example.com");
        manager.registerCustomer("Lisa Bauer", "lisa@example.com");
        manager.registerCustomer("Paul Wagner", "paul@example.com");
        manager.registerCustomer("Sarah Moser", "sarah@example.com");

        assertEquals(5, manager.getAllCustomers().size());
        assertEquals("anna@example.com", manager.getAllCustomers().get(0).getEmail());
        assertEquals("sarah@example.com", manager.getAllCustomers().get(4).getEmail());
    }

    @Test
    void getAllCustomersIsEmptyWithoutCustomers() {
        assertTrue(manager.getAllCustomers().isEmpty());
    }

    @Test
    void getCustomerFindsCustomerByEmail() {
        Customer max = manager.registerCustomer("Max Huber", "max@example.com");

        assertSame(max, manager.getCustomer("max@example.com"));
        assertNull(manager.getCustomer("unknown@example.com"));
    }
}
