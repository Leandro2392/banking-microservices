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
public class CuentasDesactivacionSuccessEvent {

    private String eventId;

    @Builder.Default
    private String eventType = "CuentasDesactivacionSuccess";

    private LocalDateTime timestamp;

    private String clienteId;

    private String clienteNombre;

    private int cuentasDesactivadas;

    private String correlationId;

    @Builder.Default
    private String serviceName = "cuenta-movimientos-service";
}
