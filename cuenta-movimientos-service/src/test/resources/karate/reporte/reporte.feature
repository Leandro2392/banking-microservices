Feature: Reporte API Tests

  Background:
    * url 'http://localhost:8082'

  Scenario: Reporte estado de cuenta
    Given path '/api/reportes/estado-cuenta'
    And param clienteId = 1
    And param fechaInicio = '2024-01-01'
    And param fechaFin = '2024-12-31'
    When method GET
    Then status 200
    And match response == '#array'
    And match each response == { cuenta: '#object', fechaInicio: '#string', fechaFin: '#string', movimientos: '#array', saldoInicial: '#number', saldoFinal: '#number', totalDebitos: '#number', totalCreditos: '#number', cantidadMovimientos: '#number', fechaGeneracion: '#string' }

  Scenario: Reporte estado de cuenta - Cliente con cuentas
    Given path '/api/reportes/estado-cuenta'
    And param clienteId = 2
    And param fechaInicio = '2024-01-01'
    And param fechaFin = '2024-12-31'
    When method GET
    Then status 200
    And match response == '#array'

  Scenario: Reporte estado de cuenta - Rango de fechas específico
    Given path '/api/reportes/estado-cuenta'
    And param clienteId = 1
    And param fechaInicio = '2024-06-01'
    And param fechaFin = '2024-06-15'
    When method GET
    Then status 200
    And match response == '#array'
