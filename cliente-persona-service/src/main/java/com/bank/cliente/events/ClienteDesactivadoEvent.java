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
public class ClienteDesactivadoEvent {


    private String eventId;

    @Builder.Default
    private String eventType = "ClienteDesactivado";

    private LocalDateTime timestamp;

    private String aggregateId;

    @Builder.Default
    private String aggregateType = "Cliente";

    private Long version;

    private String clienteId;

    private String identificacion;

    private String nombre;

    private Boolean estadoAnterior;

    private Boolean estadoNuevo;

    private String razon;

    private String correlationId;

    @Builder.Default
    private String serviceName = "cliente-persona-service";

    private String userId;
}
