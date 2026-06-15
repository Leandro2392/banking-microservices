package com.bank.cliente.service;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.exception.ClienteAlreadyExistsException;
import com.bank.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente clienteBase;

    @BeforeEach
    void setUp() {
        clienteBase = Cliente.builder()
            .id(1L)
            .nombre("Juan Perez")
            .genero("M")
            .edad(30)
            .identificacion("1234567890")
            .direccion("Calle 1")
            .telefono("0999999999")
            .contrasena("password123")
            .estado(Estado.ACTIVO)
            .build();
    }

    @Test
    void crearCliente() {
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteBase);

        Cliente resultado = clienteService.crearCliente(clienteBase);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        verify(passwordEncoder).encode(anyString());
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void crearClienteErrorDuplicado() {
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(true);

        assertThatThrownBy(() -> clienteService.crearCliente(clienteBase))
            .isInstanceOf(ClienteAlreadyExistsException.class);

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void obtenerClientePorId() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteBase));

        Optional<Cliente> resultado = clienteService.obtenerClientePorId(1L);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(1L);
    }

    @Test
    void obtenerClientePorIdNoEncontrado() {
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Cliente> resultado = clienteService.obtenerClientePorId(999L);

        assertThat(resultado).isEmpty();
    }

    @Test
    void obtenerClientePorIdentificacion() {
        when(clienteRepository.findByIdentificacion("1234567890"))
            .thenReturn(Optional.of(clienteBase));

        Optional<Cliente> resultado = clienteService.obtenerClientePorIdentificacion("1234567890");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getIdentificacion()).isEqualTo("1234567890");
    }

    @Test
    void obtenerTodosLosClientes() {
        when(clienteRepository.findAll()).thenReturn(Arrays.asList(clienteBase));

        List<Cliente> resultado = clienteService.obtenerTodosLosClientes();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Juan Perez");
    }

    @Test
    void obtenerClientesActivos() {
        when(clienteRepository.findByEstado(Estado.ACTIVO)).thenReturn(Arrays.asList(clienteBase));

        List<Cliente> resultado = clienteService.obtenerClientesPorEstado(Estado.ACTIVO);

        assertThat(resultado).isNotEmpty();
        assertThat(resultado).allMatch(c -> c.getEstado() == Estado.ACTIVO);
    }

    @Test
    void actualizarCliente() {
        Cliente clienteActualizado = Cliente.builder()
            .id(1L)
            .nombre("Juan Perez Updated")
            .genero("M")
            .edad(31)
            .identificacion("1234567890")
            .direccion("Nueva Direccion")
            .telefono("0999999999")
            .contrasena("password123")
            .estado(Estado.ACTIVO)
            .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteBase));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteActualizado);

        Cliente resultado = clienteService.actualizarCliente(1L, clienteActualizado);

        assertThat(resultado.getDireccion()).isEqualTo("Nueva Direccion");
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void desactivarClienter() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteBase));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = clienteService.cambiarEstadoCliente(1L, Estado.INACTIVO);

        assertThat(resultado.getEstado()).isEqualTo(Estado.INACTIVO);
        verify(clienteRepository).save(clienteBase);
    }

}
