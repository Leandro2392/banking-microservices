package com.bank.cliente.listener;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;
import com.bank.cliente.events.CuentasDesactivacionFailedEvent;
import com.bank.cliente.events.CuentasDesactivacionSuccessEvent;
import com.bank.cliente.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class CuentasEventListener {

    private final ClienteRepository clienteRepository;

    @KafkaListener(topics = "${kafka.topics.cuentas-desactivacion-success}", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "successKafkaListenerContainerFactory")
    public void onCuentasDesactivacionSuccess(ConsumerRecord<String, CuentasDesactivacionSuccessEvent> record, Acknowledgment acknowledgment){
        CuentasDesactivacionSuccessEvent evento = record.value();
        String correlationId = evento.getCorrelationId();

        log.info("Evento exito recibido. ClienteId={}, CuentasDesactivadas={}, CorrelationId={}",
            evento.getClienteId(), evento.getCuentasDesactivadas(), correlationId);

        try {
            Long clienteId = Long.parseLong(evento.getClienteId());
            Cliente cliente = clienteRepository.findById(clienteId).orElse(null);

            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("Error procesando evento de éxito: {}", e.getMessage(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "${kafka.topics.cuentas-desactivacion-failed}", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "failedKafkaListenerContainerFactory")
    @Transactional
    public void onCuentasDesactivacionFailed(ConsumerRecord<String, CuentasDesactivacionFailedEvent> record, Acknowledgment acknowledgment){
        CuentasDesactivacionFailedEvent evento = record.value();
        String correlationId = evento.getCorrelationId();

        log.error("Evento de FALLO recibido. ClienteId={}, Error={}, CorrelationId={}",
            evento.getClienteId(), evento.getErrorMessage(), correlationId);

        try {
            Long clienteId = Long.parseLong(evento.getClienteId());

            compensarDesactivacionCliente(clienteId, evento);

            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("Error crítico durante compensación: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void compensarDesactivacionCliente(Long clienteId, CuentasDesactivacionFailedEvent evento) {

        Cliente cliente = clienteRepository.findById(clienteId).orElse(null);

        if (cliente == null) {
            log.error("Cliente {} no encontrado", clienteId);
            return;
        }

        if (cliente.getEstado() == Estado.INACTIVO) {
            cliente.setEstado(Estado.ACTIVO);
            clienteRepository.save(cliente);

        } else {
            log.info("no requiere compensación");
        }
    }
}
