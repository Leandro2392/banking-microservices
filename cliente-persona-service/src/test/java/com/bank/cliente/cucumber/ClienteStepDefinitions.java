package com.bank.cliente.cucumber;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.dto.ClienteRequestDTO;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.dto.ClienteResponseDTO;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.exception.ClienteAlreadyExistsException;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.repository.ClienteRepository;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.service.ClienteService;
import com.bank.cliente.enums.Estado;
import io.cucumber.java.Before;
import com.bank.cliente.enums.Estado;
import io.cucumber.java.en.And;
import com.bank.cliente.enums.Estado;
import io.cucumber.java.en.Given;
import com.bank.cliente.enums.Estado;
import io.cucumber.java.en.Then;
import com.bank.cliente.enums.Estado;
import io.cucumber.java.en.When;
import com.bank.cliente.enums.Estado;
import io.cucumber.spring.CucumberContextConfiguration;
import com.bank.cliente.enums.Estado;
import org.springframework.beans.factory.annotation.Autowired;
import com.bank.cliente.enums.Estado;
import org.springframework.boot.test.context.SpringBootTest;
import com.bank.cliente.enums.Estado;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.bank.cliente.enums.Estado;
import org.springframework.test.context.ActiveProfiles;
import com.bank.cliente.enums.Estado;

import jakarta.validation.ConstraintViolation;
import com.bank.cliente.enums.Estado;
import jakarta.validation.Validator;
import com.bank.cliente.enums.Estado;
import java.util.List;
import com.bank.cliente.enums.Estado;
import java.util.Map;
import com.bank.cliente.enums.Estado;
import java.util.Set;
import com.bank.cliente.enums.Estado;

import static org.junit.jupiter.api.Assertions.*;
import com.bank.cliente.enums.Estado;

@CucumberContextConfiguration
@SpringBootTest
@ActiveProfiles("test")
public class ClienteStepDefinitions {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private Validator validator;

    private ClienteResponseDTO createdCliente;
    private Cliente retrievedCliente;
    private List<Cliente> clienteList;
    private Exception thrownException;
    private Set<ConstraintViolation<ClienteRequestDTO>> validationErrors;
    private int createdCustomersCount = 0;

    @Before
    public void setup() {
        clienteRepository.deleteAll();
        createdCliente = null;
        retrievedCliente = null;
        clienteList = null;
        thrownException = null;
        validationErrors = null;
        createdCustomersCount = 0;
    }

    @Given("the cliente service is running")
    public void theClienteServiceIsRunning() {
        assertNotNull(clienteService, "Cliente service should be available");
    }

    @When("I create a new customer with the following details:")
    public void iCreateANewCustomerWithTheFollowingDetails(Map<String, String> customerData) {
        ClienteRequestDTO request = ClienteRequestDTO.builder()
                .nombre(customerData.get("nombre"))
                .genero(customerData.get("genero"))
                .edad(Integer.parseInt(customerData.get("edad")))
                .identificacion(customerData.get("identificacion"))
                .direccion(customerData.get("direccion"))
                .telefono(customerData.get("telefono"))
                .contrasena(customerData.get("contrasena"))
                .estado(Boolean.parseBoolean(customerData.get("estado")) ? Estado.ACTIVO : Estado.INACTIVO)
                .build();

        Cliente cliente = convertirACliente(request);
        Cliente saved = clienteService.crearCliente(cliente);
        createdCliente = convertirAResponseDTO(saved);
    }

    @Then("the customer should be created successfully")
    public void theCustomerShouldBeCreatedSuccessfully() {
        assertNotNull(createdCliente, "Customer should be created");
    }

    @And("the customer should have an id assigned")
    public void theCustomerShouldHaveAnIdAssigned() {
        assertNotNull(createdCliente.getId(), "Customer ID should be assigned");
        assertTrue(createdCliente.getId() > 0, "Customer ID should be positive");
    }

    @And("the password should be encrypted")
    public void thePasswordShouldBeEncrypted() {
        Cliente saved = clienteRepository.findById(createdCliente.getId()).orElseThrow();
        assertNotEquals("1234", saved.getContrasena(), "Password should not be plain text");
        assertTrue(saved.getContrasena().startsWith("$2a$"), "Password should be BCrypt encrypted");
    }

    @Given("I want to create customers for the banking system")
    public void iWantToCreateCustomersForTheBankingSystem() {
    }

    @When("I create a customer {string} with identification {string}")
    public void iCreateACustomerWithIdentification(String nombre, String identificacion) {
        ClienteRequestDTO request = ClienteRequestDTO.builder()
                .nombre(nombre)
                .genero("M")
                .edad(30)
                .identificacion(identificacion)
                .direccion("Direccion Default")
                .telefono(identificacion)
                .contrasena("1234")
                .estado(Estado.ACTIVO)
                .build();

        Cliente cliente = convertirACliente(request);
        clienteService.crearCliente(cliente);
        createdCustomersCount++;
    }

    @Then("all {int} customers should be created successfully")
    public void allCustomersShouldBeCreatedSuccessfully(int expectedCount) {
        assertEquals(expectedCount, createdCustomersCount, "Expected number of customers created");
        long actualCount = clienteRepository.count();
        assertEquals(expectedCount, actualCount, "Expected number of customers in database");
    }

    @And("all customers should have estado as true")
    public void allCustomersShouldHaveEstadoAsTrue() {
        List<Cliente> allClientes = clienteRepository.findAll();
        assertTrue(allClientes.stream().allMatch(c -> c.getEstado() == Estado.ACTIVO),
                "All customers should have estado = true");
    }

    @Given("a customer exists with name {string}")
    public void aCustomerExistsWithName(String nombre) {
        Cliente cliente = Cliente.builder()
                .nombre(nombre)
                .genero("M")
                .edad(35)
                .identificacion("098254785")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(Estado.ACTIVO)
                .build();
        retrievedCliente = clienteService.crearCliente(cliente);
    }

    @When("I retrieve the customer by their id")
    public void iRetrieveTheCustomerByTheirId() {
        retrievedCliente = clienteService.obtenerClientePorId(retrievedCliente.getId()).orElseThrow();
    }

    @Then("the customer details should be returned")
    public void theCustomerDetailsShouldBeReturned() {
        assertNotNull(retrievedCliente, "Customer should be retrieved");
    }

    @And("the customer name should be {string}")
    public void theCustomerNameShouldBe(String expectedName) {
        assertEquals(expectedName, retrievedCliente.getNombre(), "Customer name should match");
    }

    @And("the customer identification should be {string}")
    public void theCustomerIdentificationShouldBe(String expectedIdentificacion) {
        assertEquals(expectedIdentificacion, retrievedCliente.getIdentificacion(),
                "Customer identification should match");
    }

    @Given("a customer exists with identification {string}")
    public void aCustomerExistsWithIdentification(String identificacion) {
        Cliente cliente = Cliente.builder()
                .nombre("Jose Lema")
                .genero("M")
                .edad(35)
                .identificacion(identificacion)
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(Estado.ACTIVO)
                .build();
        clienteService.crearCliente(cliente);
    }

    @When("I search for customer by identification {string}")
    public void iSearchForCustomerByIdentification(String identificacion) {
        retrievedCliente = clienteService.obtenerClientePorIdentificacion(identificacion).orElseThrow();
    }

    @Then("the customer should be found")
    public void theCustomerShouldBeFound() {
        assertNotNull(retrievedCliente, "Customer should be found");
    }

    @Given("multiple customers exist in the system")
    public void multipleCustomersExistInTheSystem() {
        clienteService.crearCliente(Cliente.builder()
                .nombre("Jose Lema").genero("M").edad(35)
                .identificacion("098254785").direccion("Direccion 1")
                .telefono("098254785").contrasena("1234").estado(Estado.ACTIVO).build());

        clienteService.crearCliente(Cliente.builder()
                .nombre("Marianela Montalvo").genero("F").edad(28)
                .identificacion("097548965").direccion("Direccion 2")
                .telefono("097548965").contrasena("5678").estado(Estado.ACTIVO).build());

        clienteService.crearCliente(Cliente.builder()
                .nombre("Juan Osorio").genero("M").edad(42)
                .identificacion("098874587").direccion("Direccion 3")
                .telefono("098874587").contrasena("1245").estado(Estado.INACTIVO).build());
    }

    @And("at least one customer is active")
    public void atLeastOneCustomerIsActive() {
        long activeCount = clienteRepository.findByEstado(Estado.ACTIVO).size();
        assertTrue(activeCount > 0, "At least one customer should be active");
    }

    @When("I request all active customers")
    public void iRequestAllActiveCustomers() {
        clienteList = clienteService.obtenerClientesPorEstado(Estado.ACTIVO);
    }

    @Then("I should receive a list of active customers only")
    public void iShouldReceiveAListOfActiveCustomersOnly() {
        assertNotNull(clienteList, "Customer list should not be null");
        assertFalse(clienteList.isEmpty(), "Customer list should not be empty");
    }

    @And("all returned customers should have estado true")
    public void allReturnedCustomersShouldHaveEstadoTrue() {
        assertTrue(clienteList.stream().allMatch(c -> c.getEstado() == Estado.ACTIVO),
                "All returned customers should be active");
    }

    @When("I search for customers with name containing {string}")
    public void iSearchForCustomersWithNameContaining(String nameFragment) {
        clienteList = clienteService.buscarClientesPorNombre(nameFragment);
    }

    @Then("at least one customer should be found")
    public void atLeastOneCustomerShouldBeFound() {
        assertNotNull(clienteList, "Customer list should not be null");
        assertFalse(clienteList.isEmpty(), "At least one customer should be found");
    }

    @And("the first customer name should contain {string}")
    public void theFirstCustomerNameShouldContain(String nameFragment) {
        assertTrue(clienteList.get(0).getNombre().contains(nameFragment),
                "Customer name should contain: " + nameFragment);
    }

    @When("I update the customer direccion to {string}")
    public void iUpdateTheCustomerDireccionTo(String newDireccion) {
        retrievedCliente.setDireccion(newDireccion);
        retrievedCliente = clienteService.actualizarCliente(retrievedCliente.getId(), retrievedCliente);
    }

    @Then("the customer should be updated successfully")
    public void theCustomerShouldBeUpdatedSuccessfully() {
        assertNotNull(retrievedCliente, "Customer should be updated");
    }

    @And("the customer direccion should be {string}")
    public void theCustomerDireccionShouldBe(String expectedDireccion) {
        assertEquals(expectedDireccion, retrievedCliente.getDireccion(),
                "Customer direccion should be updated");
    }

    @Given("an active customer exists with name {string}")
    public void anActiveCustomerExistsWithName(String nombre) {
        Cliente cliente = Cliente.builder()
                .nombre(nombre)
                .genero("M")
                .edad(35)
                .identificacion("098254785")
                .direccion("Direccion")
                .telefono("098254785")
                .contrasena("1234")
                .estado(Estado.ACTIVO)
                .build();
        retrievedCliente = clienteService.crearCliente(cliente);
    }

    @When("I change the customer estado to false")
    public void iChangeTheCustomerEstadoToFalse() {
        retrievedCliente = clienteService.cambiarEstadoCliente(retrievedCliente.getId(), Estado.INACTIVO);
    }

    @Then("the customer should be deactivated")
    public void theCustomerShouldBeDeactivated() {
        assertNotNull(retrievedCliente, "Customer should exist");
    }

    @And("the customer estado should be false")
    public void theCustomerEstadoShouldBeFalse() {
        assertEquals(Estado.INACTIVO, retrievedCliente.getEstado(), "Customer should be inactive");
    }

    @When("I try to create another customer with identification {string}")
    public void iTryToCreateAnotherCustomerWithIdentification(String identificacion) {
        try {
            Cliente cliente = Cliente.builder()
                    .nombre("Duplicate Customer")
                    .genero("M")
                    .edad(30)
                    .identificacion(identificacion)
                    .direccion("Direccion")
                    .telefono("123456789")
                    .contrasena("pass")
                    .estado(Estado.ACTIVO)
                    .build();
            clienteService.crearCliente(cliente);
        } catch (Exception e) {
            thrownException = e;
        }
    }

    @Then("the customer creation should fail")
    public void theCustomerCreationShouldFail() {
        assertNotNull(thrownException, "An exception should be thrown");
    }

    @And("I should receive an error message about duplicate identification")
    public void iShouldReceiveAnErrorMessageAboutDuplicateIdentification() {
        assertTrue(thrownException instanceof ClienteAlreadyExistsException,
                "Exception should be ClienteAlreadyExistsException");
    }

    @When("I try to create a customer with age {int}")
    public void iTryToCreateACustomerWithAge(int age) {
        ClienteRequestDTO request = ClienteRequestDTO.builder()
                .nombre("Young Customer")
                .genero("M")
                .edad(age)
                .identificacion("123456789")
                .direccion("Direccion")
                .telefono("123456789")
                .contrasena("pass")
                .estado(Estado.ACTIVO)
                .build();

        validationErrors = validator.validate(request);

        if (validationErrors.isEmpty()) {
            try {
                Cliente cliente = convertirACliente(request);
                clienteService.crearCliente(cliente);
            } catch (Exception e) {
                thrownException = e;
            }
        } else {
            thrownException = new IllegalArgumentException("Validation failed");
        }
    }

    @And("I should receive a validation error for age")
    public void iShouldReceiveAValidationErrorForAge() {
        assertFalse(validationErrors.isEmpty(), "Validation errors should exist");
        assertTrue(validationErrors.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("edad")),
                "Should have validation error for edad field");
    }

    @When("I request all customers")
    public void iRequestAllCustomers() {
        clienteList = clienteService.obtenerTodosLosClientes();
    }

    @Then("I should receive a list of all customers")
    public void iShouldReceiveAListOfAllCustomers() {
        assertNotNull(clienteList, "Customer list should not be null");
    }

    @And("the list should not be empty")
    public void theListShouldNotBeEmpty() {
        assertFalse(clienteList.isEmpty(), "Customer list should not be empty");
    }

    private Cliente convertirACliente(ClienteRequestDTO dto) {
        return Cliente.builder()
                .nombre(dto.getNombre())
                .genero(dto.getGenero())
                .edad(dto.getEdad())
                .identificacion(dto.getIdentificacion())
                .direccion(dto.getDireccion())
                .telefono(dto.getTelefono())
                .contrasena(dto.getContrasena())
                .estado(dto.getEstado())
                .build();
    }

    private ClienteResponseDTO convertirAResponseDTO(Cliente cliente) {
        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .nombre(cliente.getNombre())
                .genero(cliente.getGenero())
                .edad(cliente.getEdad())
                .identificacion(cliente.getIdentificacion())
                .direccion(cliente.getDireccion())
                .telefono(cliente.getTelefono())
                .estado(cliente.getEstado())
                .build();
    }
}
