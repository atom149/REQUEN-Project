Feature: As a Charge Point Operator (CPO), I want to view a list of all registered Customers with their current Balance, so that I can select a Customer and open their Transaction-History.

Scenario: Open list of all Customers
Given several Customers are registered
When I open the list of all Customers
Then I see every Customer with their current Balance
And I can open the Transaction-History of each Customer
