package com.bank.cliente.service;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;

import java.util.List;
import java.util.Optional;

public interface ClienteService {

    Cliente crearCliente(Cliente cliente);

    Cliente actualizarCliente(Long id, Cliente cliente);

    Optional<Cliente> obtenerClientePorId(Long id);

    Optional<Cliente> obtenerClientePorIdentificacion(String identificacion);

    List<Cliente> obtenerTodosLosClientes();

    List<Cliente> obtenerClientesPorEstado(Estado estado);

    List<Cliente> buscarClientesPorNombre(String nombre);

    void eliminarCliente(Long id);

    Cliente cambiarEstadoCliente(Long id, Estado estado);
}
