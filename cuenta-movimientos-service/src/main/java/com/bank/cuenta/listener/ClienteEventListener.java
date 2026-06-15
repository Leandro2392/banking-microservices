package com.bank.cuenta.listener;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.events.ClienteDesactivadoEvent;
import com.bank.cuenta.events.CuentasDesactivacionFailedEvent;
import com.bank.cuenta.events.CuentasDesactivacionSuccessEvent;
import com.bank.cuenta.service.CuentaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClienteEventListener {

    private final CuentaService cuentaService;
    private final KafkaTemplate<String, CuentasDesactivacionSuccessEvent> successKafkaTemplate;
    private final KafkaTemplate<String, CuentasDesactivacionFailedEvent> failedKafkaTemplate;

    @Value("${kafka.topics.cuentas-desactivacion-success}")
    private String successTopic;

    @Value("${kafka.topics.cuentas-desactivacion-failed}")
    private String failedTopic;

    @KafkaListener(topics = "${kafka.topics.cliente-events}", groupId = "${spring.kafka.consumer.group-id}", concurrency = "3"
    )
    public void onClienteEvent(ConsumerRecord<String, ClienteDesactivadoEvent> record, Acknowledgment acknowledgment){

        String key = record.key();
        ClienteDesactivadoEvent evento = record.value();
        int partition = record.partition();
        long offset = record.offset();

        log.info("Evento recibido desde Kafka. Key={}, Partition={}, Offset={}, EventType={}", key, partition, offset, evento.getEventType());

        try {
            if ("ClienteDesactivado".equals(evento.getEventType())) {
                procesarClienteDesactivado(evento);
            } else {
                log.warn("Tipo de evento no reconocido: {}", evento.getEventType());
            }

            acknowledgment.acknowledge();

            log.info("Evento procesado y offset committed. Key={}, Offset={}",
                key, offset);

        } catch (Exception e) {
            log.error("Error procesando evento de Kafka. Key={}, Offset={}, Error={}",
                key, offset, e.getMessage(), e);
            throw e;
        }
    }

    private void procesarClienteDesactivado(ClienteDesactivadoEvent evento) {
        String clienteId = evento.getClienteId();
        String correlationId = evento.getCorrelationId();

        log.info("Procesando ClienteDesactivado para clienteId={}, nombre={}, correlationId={}",
            clienteId, evento.getNombre(), correlationId);

        try {
            List<Cuenta> cuentas = cuentaService.obtenerCuentasPorCliente(clienteId);

            if (cuentas.isEmpty()) {
                log.info("No se encontraron cuentas para el clienteId={}.", clienteId);
                publicarExito(evento, 0, correlationId);
                return;
            }

            log.info("Cuentas encontradas para desactivar: {}", cuentas.size());

            int cuentasDesactivadas = 0;
            for (Cuenta cuenta : cuentas) {
                if (cuenta.getEstado() == Estado.ACTIVO) {
                    cuentaService.cambiarEstadoCuenta(cuenta.getId(), Estado.INACTIVO);
                    cuentasDesactivadas++;
                    log.info("Cuenta {} desactivada (ID: {})", cuenta.getNumeroCuenta(), cuenta.getId());
                } else {
                    log.debug("Cuenta {} ya estaba inactiva", cuenta.getNumeroCuenta());
                }
            }

            log.info("Cuentas desactivadas: {}", cuentasDesactivadas);
            publicarExito(evento, cuentasDesactivadas, correlationId);

        } catch (Exception e) {
            log.error("Error desactivando cuentas del cliente {}: {}", clienteId, e.getMessage(), e);
            publicarFallo(evento, e, correlationId);
        }
    }

    private void publicarExito(ClienteDesactivadoEvent eventoOriginal, int cuentasDesactivadas, String correlationId) {
        CuentasDesactivacionSuccessEvent evento = CuentasDesactivacionSuccessEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventType("CuentasDesactivacionSuccess")
            .timestamp(LocalDateTime.now())
            .clienteId(eventoOriginal.getClienteId())
            .clienteNombre(eventoOriginal.getNombre())
            .cuentasDesactivadas(cuentasDesactivadas)
            .correlationId(correlationId)
            .serviceName("cuenta-movimientos-service")
            .build();

        String key = "cliente-" + eventoOriginal.getClienteId();

        successKafkaTemplate.send(successTopic, key, evento)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    var metadata = result.getRecordMetadata();
                    log.info("Evento de ÉXITO publicado. Topic={}, Partition={}, Offset={}, CuentasDesactivadas={}",
                        metadata.topic(), metadata.partition(), metadata.offset(), cuentasDesactivadas);
                } else {
                    log.error("Error publicando evento de éxito: {}", ex.getMessage(), ex);
                }
            });
    }

    private void publicarFallo(ClienteDesactivadoEvent eventoOriginal, Exception error, String correlationId) {
        CuentasDesactivacionFailedEvent evento = CuentasDesactivacionFailedEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventType("CuentasDesactivacionFailed")
            .timestamp(LocalDateTime.now())
            .clienteId(eventoOriginal.getClienteId())
            .clienteNombre(eventoOriginal.getNombre())
            .errorMessage(error.getMessage())
            .errorType(error.getClass().getSimpleName())
            .cuentasAfectadas(0)
            .correlationId(correlationId)
            .serviceName("cuenta-movimientos-service")
            .build();

        String key = "cliente-" + eventoOriginal.getClienteId();

        failedKafkaTemplate.send(failedTopic, key, evento)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    var metadata = result.getRecordMetadata();
                    log.error("Evento de FALLO publicado. Topic={}, Partition={}, Offset={}",
                        metadata.topic(), metadata.partition(), metadata.offset());
                } else {
                    log.error("Error publicando evento de fallo: {}", ex.getMessage(), ex);
                }
            });
    }
}
