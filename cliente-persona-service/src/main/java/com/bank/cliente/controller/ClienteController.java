package com.bank.cliente.controller;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.dto.ClienteRequestDTO;
import com.bank.cliente.dto.ClienteResponseDTO;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.exception.ClienteNotFoundException;
import com.bank.cliente.mapper.ClienteMapper;
import com.bank.cliente.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Slf4j
public class ClienteController {

    private final ClienteService clienteService;
    private final ClienteMapper clienteMapper;

    @PostMapping
    public ResponseEntity<ClienteResponseDTO> crearCliente(@Valid @RequestBody ClienteRequestDTO requestDTO) {
        log.info("Creando nuevo cliente");

        Cliente cliente = clienteMapper.toEntity(requestDTO);
        Cliente clienteCreado = clienteService.crearCliente(cliente);

        log.info("Cliente creado exitosamente con ID: {}", clienteCreado.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(clienteMapper.toResponseDTO(clienteCreado));
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> obtenerTodosLosClientes() {
        log.info("Obteniendo clientes");

        List<ClienteResponseDTO> responseDTOs = clienteService.obtenerTodosLosClientes().stream()
            .map(clienteMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> obtenerClientePorId(@PathVariable Long id) {
        log.info("Obtener cliente por ID: {}", id);

        Cliente cliente = clienteService.obtenerClientePorId(id)
            .orElseThrow(() -> ClienteNotFoundException.porId(id));

        return ResponseEntity.ok(clienteMapper.toResponseDTO(cliente));
    }

    @GetMapping("/identificacion/{identificacion}")
    public ResponseEntity<ClienteResponseDTO> obtenerClientePorIdentificacion(@PathVariable String identificacion) {
        log.info("Obtener cliente por identificación: {}", identificacion);

        Cliente cliente = clienteService.obtenerClientePorIdentificacion(identificacion)
            .orElseThrow(() -> ClienteNotFoundException.porIdentificacion(identificacion));

        return ResponseEntity.ok(clienteMapper.toResponseDTO(cliente));
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ClienteResponseDTO>> obtenerClientesActivos() {
        log.info("Obteniendo clientes activos");

        List<ClienteResponseDTO> responseDTOs = clienteService.obtenerClientesPorEstado(Estado.ACTIVO).stream()
            .map(clienteMapper::toResponseDTO)
            .collect(Collectors.toList());

        log.info("Hay {} clientes activos", responseDTOs.size());

        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClienteResponseDTO>> buscarClientesPorNombre(@RequestParam String nombre) {
        log.info("GET /api/clientes/search?nombre={} - Buscar clientes por nombre", nombre);

        List<ClienteResponseDTO> responseDTOs = clienteService.buscarClientesPorNombre(nombre).stream()
            .map(clienteMapper::toResponseDTO)
            .collect(Collectors.toList());

        log.info("Hay {} clientes con nombre {}", responseDTOs.size(), nombre);

        return ResponseEntity.ok(responseDTOs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> actualizarCliente(@PathVariable Long id, @Valid @RequestBody ClienteRequestDTO requestDTO) {
        log.info("Actualizando cliente con ID: {}", id);

        Cliente cliente = clienteMapper.toEntity(requestDTO);
        Cliente clienteActualizado = clienteService.actualizarCliente(id, cliente);

        log.info("Cliente actualizado exitosamente");

        return ResponseEntity.ok(clienteMapper.toResponseDTO(clienteActualizado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ClienteResponseDTO> cambiarEstadoCliente(@PathVariable Long id, @RequestParam Estado estado){
        log.info("Cambiando estado de cliente: {} a {}", id, estado);

        Cliente clienteActualizado = clienteService.cambiarEstadoCliente(id, estado);

        log.info("Estado del cliente actualizado");

        return ResponseEntity.ok(clienteMapper.toResponseDTO(clienteActualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        log.info("Eliminando cliente: {}", id);

        clienteService.eliminarCliente(id);

        log.info("Cliente {} eliminado exitosamente", id);

        return ResponseEntity.noContent().build();
    }
}
