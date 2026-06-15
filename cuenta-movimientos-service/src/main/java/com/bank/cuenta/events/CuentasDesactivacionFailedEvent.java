package com.bank.cuenta.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentasDesactivacionFailedEvent {

    private String eventId;

    @Builder.Default
    private String eventType = "CuentasDesactivacionFailed";

    private LocalDateTime timestamp;

    private String clienteId;

    private String clienteNombre;

    private String errorMessage;

    private String errorType;

    private int cuentasAfectadas;

    private String correlationId;

    @Builder.Default
    private String serviceName = "cuenta-movimientos-service";
}
