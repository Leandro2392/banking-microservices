package com.bank.cliente.service;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.events.ClienteDesactivadoEvent;
import com.bank.cliente.exception.ClienteAlreadyExistsException;
import com.bank.cliente.exception.ClienteNotFoundException;
import com.bank.cliente.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    private final PasswordEncoder passwordEncoder;

    private final KafkaTemplate<String, ClienteDesactivadoEvent> kafkaTemplate;

    @Value("${kafka.topics.cliente-events}")
    private String topicClienteEvents;

    @Override
    public Cliente crearCliente(Cliente cliente) {
        log.info("Creando nuevo cliente con identificación: {}", cliente.getIdentificacion());

        if (clienteRepository.existsByIdentificacion(cliente.getIdentificacion())) {
            log.warn("Intento de crear cliente con identificación duplicada: {}", cliente.getIdentificacion());
            throw ClienteAlreadyExistsException.porIdentificacion(cliente.getIdentificacion());
        }

        String contrasenaOriginal = cliente.getContrasena();
        String contrasenaEncriptada = passwordEncoder.encode(contrasenaOriginal);
        cliente.setContrasena(contrasenaEncriptada);

        log.debug("Contraseña encriptada para cliente: {}", cliente.getIdentificacion());

        if (cliente.getEstado() == null) {
            cliente.setEstado(Estado.ACTIVO);
        }

        Cliente clienteGuardado = clienteRepository.save(cliente);

        log.info("Cliente creado exitosamente con ID: {}", clienteGuardado.getId());

        return clienteGuardado;
    }


    @Override
    public Cliente actualizarCliente(Long id, Cliente clienteActualizado) {
        log.info("Actualizando cliente con ID: {}", id);

        Cliente clienteExistente = clienteRepository.findById(id)
            .orElseThrow(() -> {
                log.error("Cliente no encontrado con ID: {}", id);
                return ClienteNotFoundException.porId(id);
            });

        String nuevaIdentificacion = clienteActualizado.getIdentificacion();
        String identificacionAnterior = clienteExistente.getIdentificacion();

        if (!identificacionAnterior.equals(nuevaIdentificacion)) {
            if (clienteRepository.existsByIdentificacion(nuevaIdentificacion)) {
                log.warn("Intento de actualizar con identificación duplicada: {}", nuevaIdentificacion);
                throw ClienteAlreadyExistsException.porIdentificacion(nuevaIdentificacion);
            }
        }

        clienteExistente.setNombre(clienteActualizado.getNombre());
        clienteExistente.setGenero(clienteActualizado.getGenero());
        clienteExistente.setEdad(clienteActualizado.getEdad());
        clienteExistente.setIdentificacion(nuevaIdentificacion);
        clienteExistente.setDireccion(clienteActualizado.getDireccion());
        clienteExistente.setTelefono(clienteActualizado.getTelefono());

        String nuevaContrasena = clienteActualizado.getContrasena();
        if (nuevaContrasena != null && !nuevaContrasena.isEmpty()) {
            if (!nuevaContrasena.startsWith("$2a$")) {
                String contrasenaEncriptada = passwordEncoder.encode(nuevaContrasena);
                clienteExistente.setContrasena(contrasenaEncriptada);
                log.debug("Contraseña actualizada, ID: {}", id);
            } else {
                clienteExistente.setContrasena(nuevaContrasena);
            }
        }

        clienteExistente.setEstado(clienteActualizado.getEstado());

        Cliente clienteActualizadoFinal = clienteRepository.save(clienteExistente);

        log.info("Cliente actualizado");

        return clienteActualizadoFinal;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cliente> obtenerClientePorId(Long id) {
        log.debug("Buscando cliente por ID: {}", id);
        return clienteRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cliente> obtenerClientePorIdentificacion(String identificacion) {
        log.debug("Buscando cliente por identificación: {}", identificacion);
        return clienteRepository.findByIdentificacion(identificacion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> obtenerTodosLosClientes() {
        log.debug("Obteniendo todos los clientes");
        List<Cliente> clientes = clienteRepository.findAll();
        return clientes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> obtenerClientesPorEstado(Estado estado) {
        List<Cliente> clientes = clienteRepository.findByEstado(estado);
        return clientes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> buscarClientesPorNombre(String nombre) {
        List<Cliente> clientes = clienteRepository.findByNombreContainingIgnoreCase(nombre);
        return clientes;
    }


    @Override
    public void eliminarCliente(Long id) {
        log.info("Eliminando cliente con ID: {}", id);

        if (!clienteRepository.existsById(id)) {
            throw ClienteNotFoundException.porId(id);
        }

        clienteRepository.deleteById(id);

        log.info("Cliente eliminado exitosamente");
    }

    @Override
    public Cliente cambiarEstadoCliente(Long id, Estado estado) {

        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> ClienteNotFoundException.porId(id));

        Estado estadoAnterior = cliente.getEstado();
        cliente.setEstado(estado);
        Cliente clienteActualizado = clienteRepository.save(cliente);

        if (estadoAnterior == Estado.ACTIVO && estado == Estado.INACTIVO) {
            publicarEventoClienteDesactivado(clienteActualizado, estadoAnterior);
        }

        return clienteActualizado;
    }

    private void publicarEventoClienteDesactivado(Cliente cliente, Estado estadoAnterior) {
        try {
            ClienteDesactivadoEvent evento = ClienteDesactivadoEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("ClienteDesactivado")
                .timestamp(LocalDateTime.now())
                .aggregateId("cliente-" + cliente.getId())
                .aggregateType("Cliente")
                .version(0L)
                .clienteId(cliente.getId().toString())
                .identificacion(cliente.getIdentificacion())
                .nombre(cliente.getNombre())
                .estadoAnterior(estadoAnterior == Estado.ACTIVO)
                .estadoNuevo(cliente.getEstado() == Estado.ACTIVO)
                .razon("Estado cambiado manualmente")
                .correlationId(UUID.randomUUID().toString())
                .serviceName("cliente-persona-service")
                .userId("admin")
                .build();

            String key = "cliente-" + cliente.getId();

            kafkaTemplate.send(topicClienteEvents, key, evento)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        var metadata = result.getRecordMetadata();
                        log.info("Evento ClienteDesactivado publicado a Kafka. Topic={}, Partition={}, Offset={}, Key={}",
                            metadata.topic(),
                            metadata.partition(),
                            metadata.offset(),
                            key);
                    } else {
                        log.error("Error publicando evento a Kafka: {}", ex.getMessage(), ex);
                    }
                });

        } catch (Exception e) {
            log.error("Excepción al publicar evento a Kafka: {}", e.getMessage(), e);
        }
    }
}
