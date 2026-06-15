Feature: Cuenta API Tests

  Background:
    * url 'http://localhost:8082'
    * def randomCuenta = function(){ return '' + (1000000000 + java.lang.Math.floor(java.lang.Math.random() * 9000000000)) }
    * def cuentaJoseAhorros = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 2000.00, estado: 'ACTIVO', clienteId: 1 }
    * def cuentaMarianelaCorriente = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'CORRIENTE', saldoInicial: 100.00, estado: 'ACTIVO', clienteId: 2 }
    * def cuentaJuanAhorros = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 0.00, estado: 'ACTIVO', clienteId: 3 }
    * def cuentaMarianela2 = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 540.00, estado: 'ACTIVO', clienteId: 2 }

  Scenario: Crear cuenta - Jose Lema Ahorros
    Given path '/api/cuentas'
    And request cuentaJoseAhorros
    When method POST
    Then status 201
    And match response.tipoCuenta == 'AHORROS'
    And match response.estado == 'ACTIVO'

  Scenario: Crear cuenta - Marianela Corriente
    Given path '/api/cuentas'
    And request cuentaMarianelaCorriente
    When method POST
    Then status 201
    And match response.tipoCuenta == 'CORRIENTE'

  Scenario: Crear cuenta - Juan Osorio Ahorros
    Given path '/api/cuentas'
    And request cuentaJuanAhorros
    When method POST
    Then status 201
    And match response.tipoCuenta == 'AHORROS'

  Scenario: Crear cuenta - Marianela Ahorros
    Given path '/api/cuentas'
    And request cuentaMarianela2
    When method POST
    Then status 201
    And match response.tipoCuenta == 'AHORROS'

  Scenario: Listar todas las cuentas
    Given path '/api/cuentas'
    When method GET
    Then status 200
    And match response == '#array'
    And match each response == { id: '#number', numeroCuenta: '#string', tipoCuenta: '#string', saldo: '#number', estado: '#string', clienteId: '#string' }

  Scenario: Obtener cuenta por ID
    Given path '/api/cuentas'
    And request cuentaJoseAhorros
    When method POST
    Then status 201
    * def cuentaId = response.id
    Given path '/api/cuentas/' + cuentaId
    When method GET
    Then status 200
    And match response.id == cuentaId
    And match response.tipoCuenta == 'AHORROS'

  Scenario: Obtener cuentas por cliente
    Given path '/api/cuentas/cliente/1'
    When method GET
    Then status 200
    And match response == '#array'

  Scenario: Buscar cuenta por numero
    Given path '/api/cuentas'
    And request cuentaJoseAhorros
    When method POST
    Then status 201
    * def numeroCuenta = response.numeroCuenta
    Given path '/api/cuentas/numero/' + numeroCuenta
    When method GET
    Then status 200
    And match response.numeroCuenta == numeroCuenta

  Scenario: Actualizar cuenta
    Given path '/api/cuentas'
    And request cuentaJoseAhorros
    When method POST
    Then status 201
    * def cuentaId = response.id
    * def numeroCuenta = response.numeroCuenta
    * def cuentaActualizada = { numeroCuenta: '#(numeroCuenta)', tipoCuenta: 'AHORROS', estado: 'ACTIVO', clienteId: 1 }
    Given path '/api/cuentas/' + cuentaId
    And request cuentaActualizada
    When method PUT
    Then status 200
    And match response.numeroCuenta == numeroCuenta
    And match response.tipoCuenta == 'AHORROS'

  Scenario: Cambiar estado de cuenta
    Given path '/api/cuentas'
    And request cuentaJoseAhorros
    When method POST
    Then status 201
    * def cuentaId = response.id
    Given path '/api/cuentas/' + cuentaId + '/estado'
    And param estado = 'INACTIVO'
    When method PATCH
    Then status 200
    And match response.estado == 'INACTIVO'
