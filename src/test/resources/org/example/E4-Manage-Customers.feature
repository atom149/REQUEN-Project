Feature: E4 Manage Customers
  Create, read, update and delete (deactivate) Customer Accounts and view the Transaction-History
  and Balance of any Customer Account at any time.

  Rule: US-O12 Read list of all Customers - As a Charge Point Operator (CPO), I want to view a list of all registered Customers with their current Balance, so that I can select a Customer and open their Transaction-History.

    Scenario: Open list of all Customers
      Given the following Customers are registered:
        | name        | email             |
        | Anna Gruber | anna@example.com  |
        | Max Huber   | max@example.com   |
        | Lisa Bauer  | lisa@example.com  |
        | Paul Wagner | paul@example.com  |
        | Sarah Moser | sarah@example.com |
      When I open the list of all Customers
      Then I see every Customer with their current Balance
      And I can open the Transaction-History of each Customer

    Scenario: No Customer registered yet
      Given no Customer is registered yet
      When I open the list of all Customers
      Then the list of all Customers is empty
