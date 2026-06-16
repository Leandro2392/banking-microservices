package com.bank.cuenta.dto;

import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaResponseDTO {

    private Long id;

    private String numeroCuenta;

    private TipoCuenta tipoCuenta;

    private BigDecimal saldo;

    private Estado estado;

    private String clienteId;
}
