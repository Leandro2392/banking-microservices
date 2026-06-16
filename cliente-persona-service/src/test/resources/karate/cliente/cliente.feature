Feature: Cliente API Tests

  Background:
    * url 'http://localhost:8081'
    * def randomId = function(){ return '' + java.lang.Math.floor(java.lang.Math.random() * 1000000000) }

  Scenario: Crear cliente - Jose Lema
    * def identificacion = randomId()
    * def clienteJose = { nombre: 'Jose Lema', genero: 'M', edad: 35, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJose
    When method POST
    Then status 201
    And match response.nombre == 'Jose Lema'
    And match response.genero == 'M'
    And match response.edad == 35
    And match response.estado == 'ACTIVO'

  Scenario: Crear cliente - Marianela Montalvo
    * def identificacion = randomId()
    * def clienteMarianela = { nombre: 'Marianela Montalvo', genero: 'F', edad: 28, identificacion: '#(identificacion)', direccion: 'Amazonas y NNUU', telefono: '#(identificacion)', contrasena: '5678', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteMarianela
    When method POST
    Then status 201
    And match response.nombre == 'Marianela Montalvo'

  Scenario: Crear cliente - Juan Osorio
    * def identificacion = randomId()
    * def clienteJuan = { nombre: 'Juan Osorio', genero: 'M', edad: 42, identificacion: '#(identificacion)', direccion: '13 junio y Equinoccial', telefono: '#(identificacion)', contrasena: '1245', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJuan
    When method POST
    Then status 201
    And match response.nombre == 'Juan Osorio'

  Scenario: Listar todos los clientes
    Given path '/api/clientes'
    When method GET
    Then status 200
    And match response == '#array'
    And match each response == { id: '#number', nombre: '#string', genero: '#string', edad: '#number', identificacion: '#string', direccion: '#string', telefono: '#string', estado: '#string' }

  Scenario: Obtener cliente por ID
    * def identificacion = randomId()
    * def clienteJose = { nombre: 'Jose Lema', genero: 'M', edad: 35, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJose
    When method POST
    Then status 201
    * def clienteId = response.id
    Given path '/api/clientes/' + clienteId
    When method GET
    Then status 200
    And match response.id == clienteId
    And match response.nombre == 'Jose Lema'

  Scenario: Buscar cliente por identificacion
    * def identificacion = randomId()
    * def clienteJose = { nombre: 'Jose Lema', genero: 'M', edad: 35, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJose
    When method POST
    Then status 201
    * def identificacionCreada = response.identificacion
    Given path '/api/clientes/identificacion/' + identificacionCreada
    When method GET
    Then status 200
    And match response.identificacion == identificacionCreada

  Scenario: Listar clientes activos
    Given path '/api/clientes/activos'
    When method GET
    Then status 200
    And match response == '#array'

  Scenario: Buscar cliente por nombre
    Given path '/api/clientes/search'
    And param nombre = 'Jose'
    When method GET
    Then status 200
    And match response == '#array'

  Scenario: Actualizar cliente
    * def identificacion = randomId()
    * def clienteJose = { nombre: 'Jose Lema', genero: 'M', edad: 35, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJose
    When method POST
    Then status 201
    * def clienteId = response.id
    * def clienteActualizado = { nombre: 'Jose Lema Actualizado', genero: 'M', edad: 36, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal - Casa Nueva 456', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes/' + clienteId
    And request clienteActualizado
    When method PUT
    Then status 200
    And match response.nombre == 'Jose Lema Actualizado'
    And match response.edad == 36

  Scenario: Cambiar estado de cliente
    * def identificacion = randomId()
    * def clienteJose = { nombre: 'Jose Lema', genero: 'M', edad: 35, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJose
    When method POST
    Then status 201
    * def clienteId = response.id
    Given path '/api/clientes/' + clienteId + '/estado'
    And param estado = 'INACTIVO'
    When method PATCH
    Then status 200
    And match response.estado == 'INACTIVO'

  Scenario: Eliminar cliente
    * def identificacion = randomId()
    * def clienteJose = { nombre: 'Jose Lema', genero: 'M', edad: 35, identificacion: '#(identificacion)', direccion: 'Otavalo sn y principal', telefono: '#(identificacion)', contrasena: '1234', estado: 'ACTIVO' }
    Given path '/api/clientes'
    And request clienteJose
    When method POST
    Then status 201
    * def clienteId = response.id
    Given path '/api/clientes/' + clienteId
    When method DELETE
    Then status 204
