package com.bank.cuenta.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteEstadoCuentaDTO {

    private CuentaResponseDTO cuenta;

    private LocalDateTime fechaInicio;

    private LocalDateTime fechaFin;

    private List<MovimientoResponseDTO> movimientos;

    private BigDecimal saldoInicial;

    private BigDecimal saldoFinal;

    private BigDecimal totalDebitos;

    private BigDecimal totalCreditos;

    private int cantidadMovimientos;

    @Builder.Default
    private LocalDateTime fechaGeneracion = LocalDateTime.now();
}
