Feature: Customer Management
  As a bank administrator
  I want to manage customer information
  So that I can maintain accurate customer records

  Background:
    Given the cliente service is running

  Scenario: Successfully create a new customer
    When I create a new customer with the following details:
      | nombre         | Jose Lema               |
      | genero         | M                       |
      | edad           | 35                      |
      | identificacion | 098254785               |
      | direccion      | Otavalo sn y principal  |
      | telefono       | 098254785               |
      | contrasena     | 1234                    |
      | estado         | true                    |
    Then the customer should be created successfully
    And the customer should have an id assigned
    And the password should be encrypted

  Scenario: Retrieve customer by ID
    Given a customer exists with name "Jose Lema"
    When I retrieve the customer by their id
    Then the customer details should be returned
    And the customer name should be "Jose Lema"

  Scenario: Search customer by identification number
    Given a customer exists with identification "098254785"
    When I search for customer by identification "098254785"
    Then the customer should be found
    And the customer name should be "Jose Lema"

  Scenario: Update customer information
    Given a customer exists with name "Jose Lema"
    When I update the customer direccion to "Nueva Direccion 123"
    Then the customer should be updated successfully
    And the customer direccion should be "Nueva Direccion 123"

  Scenario: Cannot create customer with duplicate identification
    Given a customer exists with identification "098254785"
    When I try to create another customer with identification "098254785"
    Then the customer creation should fail
    And I should receive an error message about duplicate identification
