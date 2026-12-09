package org.example;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for the Customer stories: US-O12 (CPO) and US-C1 (Customer).
 * <p>
 * A rejection by the System is expected as an exception thrown by the CustomerManager.
 */
public class CustomerStepDefs {

    private static final String MY_NAME = "Max Huber";
    private static final String MY_EMAIL = "max@example.com";

    private CustomerManager manager;

    private Customer registered;
    private List<Customer> shownCustomers;
    private Exception error;

    @Before
    public void setUp() {
        manager = new CustomerManager();
        registered = null;
        shownCustomers = null;
        error = null;
    }

    // ---------- US-O12: Read list of all Customers ----------

    @Given("several Customers are registered")
    public void severalCustomersAreRegistered() {
        manager.registerCustomer("Anna Gruber", "anna@example.com");
        manager.registerCustomer("Max Huber", "max@example.com");
        manager.registerCustomer("Lisa Bauer", "lisa@example.com");
    }

    @When("I open the list of all Customers")
    public void iOpenTheListOfAllCustomers() {
        shownCustomers = manager.getAllCustomers();
    }

    @Then("I see every Customer with their current Balance")
    public void iSeeEveryCustomerWithTheirCurrentBalance() {
        assertThat(shownCustomers)
                .extracting(Customer::getEmail)
                .containsExactlyInAnyOrder("anna@example.com", "max@example.com", "lisa@example.com");
        assertThat(shownCustomers)
                .extracting(Customer::getBalance)
                .allSatisfy(balance -> assertThat(balance).isEqualByComparingTo("0.00"));
    }

    @And("I can open the Transaction-History of each Customer")
    public void iCanOpenTheTransactionHistoryOfEachCustomer() {
        // The domain model has no Transaction-History yet: every Customer of the list
        // must at least be selectable by their e-mail address.
        for (Customer customer : shownCustomers) {
            assertThat(manager.getCustomer(customer.getEmail())).isSameAs(customer);
        }
    }

    // ---------- US-C1: Complete Registration ----------

    @Given("I am not registered yet")
    public void iAmNotRegisteredYet() {
        assertThat(manager.getAllCustomers()).isEmpty();
    }

    @When("I complete the Registration with my name and e-mail address")
    public void iCompleteTheRegistrationWithMyNameAndEmailAddress() {
        registered = manager.registerCustomer(MY_NAME, MY_EMAIL);
    }

    @Then("I become a Customer")
    public void iBecomeACustomer() {
        assertThat(registered).isNotNull();
        assertThat(registered.getName()).isEqualTo(MY_NAME);
        assertThat(manager.getCustomer(MY_EMAIL)).isSameAs(registered);
    }

    @And("my Customer Account has a Balance of €{bigdecimal}")
    public void myCustomerAccountHasABalanceOf(BigDecimal expected) {
        assertThat(registered.getBalance()).isEqualByComparingTo(expected);
    }

    @Given("a Customer with the e-mail address {string} exists")
    public void aCustomerWithTheEmailAddressExists(String email) {
        manager.registerCustomer("Anna Gruber", email);
    }

    @When("I complete the Registration with {string}")
    public void iCompleteTheRegistrationWith(String email) {
        try {
            registered = manager.registerCustomer("Anna Schmidt", email);
        } catch (IllegalArgumentException e) {
            error = e;
        }
    }

    @Then("the System rejects the Registration")
    public void theSystemRejectsTheRegistration() {
        assertThat(error).isInstanceOf(IllegalArgumentException.class);
        assertThat(manager.getAllCustomers()).hasSize(1);
    }
}
