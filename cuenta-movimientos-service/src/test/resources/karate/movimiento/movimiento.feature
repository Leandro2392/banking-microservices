Feature: Movimiento API Tests

  Background:
    * url 'http://localhost:8082'
    * def randomCuenta = function(){ return '' + (1000000000 + java.lang.Math.floor(java.lang.Math.random() * 9000000000)) }

  Scenario: Registrar movimiento - Retiro
    * def cuentaTest = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 2000.00, estado: 'ACTIVO', clienteId: 1 }
    Given path '/api/cuentas'
    And request cuentaTest
    When method POST
    Then status 201
    * def cuentaId = response.id
    * def movimientoRetiro = { cuentaId: '#(cuentaId)', tipoMovimiento: 'DEBITO', valor: 575.00, descripcion: 'Retiro de 575' }
    Given path '/api/movimientos'
    And request movimientoRetiro
    When method POST
    Then status 201
    And match response.tipoMovimiento == 'DEBITO'
    And match response.valor == 575
    And match response.descripcion == 'Retiro de 575'

  Scenario: Registrar movimiento - Deposito
    * def cuentaTest = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 2000.00, estado: 'ACTIVO', clienteId: 1 }
    Given path '/api/cuentas'
    And request cuentaTest
    When method POST
    Then status 201
    * def cuentaId = response.id
    * def movimientoDeposito = { cuentaId: '#(cuentaId)', tipoMovimiento: 'CREDITO', valor: 600.00, descripcion: 'Deposito de 600' }
    Given path '/api/movimientos'
    And request movimientoDeposito
    When method POST
    Then status 201
    And match response.tipoMovimiento == 'CREDITO'
    And match response.valor == 600

  Scenario: Validar saldo insuficiente
    * def cuentaTest = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 2000.00, estado: 'ACTIVO', clienteId: 1 }
    Given path '/api/cuentas'
    And request cuentaTest
    When method POST
    Then status 201
    * def cuentaId = response.id
    * def movimientoExcesivo = { cuentaId: '#(cuentaId)', tipoMovimiento: 'DEBITO', valor: 999999.00, descripcion: 'Intento de retiro excesivo' }
    Given path '/api/movimientos'
    And request movimientoExcesivo
    When method POST
    Then status 422
    And match response.message contains 'Saldo insuficiente'

  Scenario: Obtener movimiento por ID
    * def cuentaTest = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 2000.00, estado: 'ACTIVO', clienteId: 1 }
    Given path '/api/cuentas'
    And request cuentaTest
    When method POST
    Then status 201
    * def cuentaId = response.id
    * def movimiento = { cuentaId: '#(cuentaId)', tipoMovimiento: 'CREDITO', valor: 500.00, descripcion: 'Deposito test' }
    Given path '/api/movimientos'
    And request movimiento
    When method POST
    Then status 201
    * def movimientoId = response.id
    Given path '/api/movimientos/' + movimientoId
    When method GET
    Then status 200
    And match response.id == movimientoId

  Scenario: Obtener movimientos por cuenta
    * def cuentaTest = { numeroCuenta: '#(randomCuenta())', tipoCuenta: 'AHORROS', saldoInicial: 2000.00, estado: 'ACTIVO', clienteId: 1 }
    Given path '/api/cuentas'
    And request cuentaTest
    When method POST
    Then status 201
    * def cuentaId = response.id
    * def movimiento1 = { cuentaId: '#(cuentaId)', tipoMovimiento: 'CREDITO', valor: 100.00, descripcion: 'Deposito 1' }
    Given path '/api/movimientos'
    And request movimiento1
    When method POST
    Then status 201
    * def movimiento2 = { cuentaId: '#(cuentaId)', tipoMovimiento: 'CREDITO', valor: 200.00, descripcion: 'Deposito 2' }
    Given path '/api/movimientos'
    And request movimiento2
    When method POST
    Then status 201
    Given path '/api/movimientos/cuenta/' + cuentaId
    When method GET
    Then status 200
    And match response == '#array'
    And match response == '#[2]'
