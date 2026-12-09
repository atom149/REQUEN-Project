Feature: As a person, I want to complete the Registration, so that I become a Customer with a prepaid Customer Account.

Scenario: Successful Registration
Given I am not registered yet
When I complete the Registration with my name and e-mail address
Then I become a Customer
And my Customer Account has a Balance of €0.00

Scenario: E-mail address already registered
Given a Customer with the e-mail address "anna@example.com" exists
When I complete the Registration with "anna@example.com"
Then the System rejects the Registration
