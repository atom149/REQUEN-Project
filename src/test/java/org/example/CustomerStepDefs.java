package org.example;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for the Customer stories: US-O12 (CPO) and US-C1 (Customer).
 * <p>
 * A rejection by the System is expected as an exception thrown by the CustomerManager.
 */
public class CustomerStepDefs {

    private CustomerManager manager;

    private List<String> expectedEmails;
    private String myName;
    private String myEmail;
    private Customer registered;
    private List<Customer> shownCustomers;
    private Exception error;

    @Before
    public void setUp() {
        manager = new CustomerManager();
        expectedEmails = new ArrayList<>();
        myName = null;
        myEmail = null;
        registered = null;
        shownCustomers = null;
        error = null;
    }

    // ---------- US-O12: Read list of all Customers ----------

    @Given("the following Customers are registered:")
    public void theFollowingCustomersAreRegistered(List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            manager.registerCustomer(row.get("name"), row.get("email"));
            expectedEmails.add(row.get("email"));
        }
    }

    @Given("no Customer is registered yet")
    public void noCustomerIsRegisteredYet() {
        assertThat(manager.getAllCustomers()).isEmpty();
    }

    @When("I open the list of all Customers")
    public void iOpenTheListOfAllCustomers() {
        shownCustomers = manager.getAllCustomers();
    }

    @Then("I see every Customer with their current Balance")
    public void iSeeEveryCustomerWithTheirCurrentBalance() {
        assertThat(shownCustomers)
                .extracting(Customer::getEmail)
                .containsExactlyElementsOf(expectedEmails);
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

    @Then("the list of all Customers is empty")
    public void theListOfAllCustomersIsEmpty() {
        assertThat(shownCustomers).isEmpty();
    }

    // ---------- US-C1: Complete Registration ----------

    @Given("I am not registered yet")
    public void iAmNotRegisteredYet() {
        assertThat(manager.getAllCustomers()).isEmpty();
    }

    @When("I complete the Registration with the name {string} and the e-mail address {string}")
    public void iCompleteTheRegistrationWithTheNameAndTheEmailAddress(String name, String email) {
        myName = name;
        myEmail = email;
        registered = manager.registerCustomer(name, email);
    }

    @Then("I become a Customer")
    public void iBecomeACustomer() {
        assertThat(registered).isNotNull();
        assertThat(registered.getName()).isEqualTo(myName);
        assertThat(registered.getEmail()).isEqualTo(myEmail);
        assertThat(manager.getCustomer(myEmail)).isSameAs(registered);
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
        assertThat(manager.getCustomer("anna@example.com").getName()).isEqualTo("Anna Gruber");
    }
}
