package com.bank.cliente.repository;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    void guardarCliente() {
        Cliente cliente = Cliente.builder()
            .nombre("Juan Perez")
            .genero("M")
            .edad(30)
            .identificacion("1234567890")
            .direccion("Calle 1")
            .telefono("0999999999")
            .contrasena("password123")
            .estado(Estado.ACTIVO)
            .build();

        Cliente saved = clienteRepository.save(cliente);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNombre()).isEqualTo("Juan Perez");
    }

    @Test
    void encontrarClientePorId() {
        Cliente cliente = clienteRepository.save(Cliente.builder()
            .nombre("Maria Garcia")
            .genero("F")
            .edad(25)
            .identificacion("0987654321")
            .direccion("Calle 2")
            .telefono("0988888888")
            .contrasena("pass456")
            .estado(Estado.ACTIVO)
            .build());

        Optional<Cliente> found = clienteRepository.findById(cliente.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getNombre()).isEqualTo("Maria Garcia");
    }

    @Test
    void encontrarClientePorIdentificacion() {
        clienteRepository.save(Cliente.builder()
            .nombre("Carlos Lopez")
            .genero("M")
            .edad(40)
            .identificacion("1122334455")
            .direccion("Calle 3")
            .telefono("0977777777")
            .contrasena("pass789")
            .estado(Estado.ACTIVO)
            .build());

        Optional<Cliente> found = clienteRepository.findByIdentificacion("1122334455");

        assertThat(found).isPresent();
        assertThat(found.get().getNombre()).isEqualTo("Carlos Lopez");
    }

    @Test
    void encontrarActivos() {
        clienteRepository.save(Cliente.builder()
            .nombre("Ana Martinez")
            .genero("F")
            .edad(28)
            .identificacion("5566778899")
            .direccion("Calle 4")
            .telefono("0966666666")
            .contrasena("pass000")
            .estado(Estado.ACTIVO)
            .build());

        List<Cliente> activos = clienteRepository.findByEstado(Estado.ACTIVO);

        assertThat(activos).isNotEmpty();
        assertThat(activos).allMatch(c -> c.getEstado() == Estado.ACTIVO);
    }

}
