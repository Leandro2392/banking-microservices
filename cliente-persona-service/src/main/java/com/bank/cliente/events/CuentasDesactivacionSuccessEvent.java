package com.bank.cliente.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentasDesactivacionSuccessEvent {

    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private String clienteId;
    private String clienteNombre;
    private int cuentasDesactivadas;
    private String correlationId;
    private String serviceName;
}
