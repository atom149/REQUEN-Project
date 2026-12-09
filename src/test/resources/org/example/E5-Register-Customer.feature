Feature: E5 Register Customer
  A person completes the Registration and receives a prepaid Customer Account;
  the Customer can maintain or close it.

  Rule: US-C1 Complete Registration - As a person, I want to complete the Registration, so that I become a Customer with a prepaid Customer Account.

    Scenario Outline: Successful Registration
      Given I am not registered yet
      When I complete the Registration with the name "<name>" and the e-mail address "<email>"
      Then I become a Customer
      And my Customer Account has a Balance of €0.00

      Examples: 5 Customers
        | name        | email             |
        | Anna Gruber | anna@example.com  |
        | Max Huber   | max@example.com   |
        | Lisa Bauer  | lisa@example.com  |
        | Paul Wagner | paul@example.com  |
        | Sarah Moser | sarah@example.com |

    Scenario: E-mail address already registered
      Given a Customer with the e-mail address "anna@example.com" exists
      When I complete the Registration with "anna@example.com"
      Then the System rejects the Registration
