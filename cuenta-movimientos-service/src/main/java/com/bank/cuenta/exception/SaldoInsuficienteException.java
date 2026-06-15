package com.bank.cuenta.exception;

import java.math.BigDecimal;

public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(String mensaje) {
        super(mensaje);
    }

    public static SaldoInsuficienteException detalles(
        String numeroCuenta,
        BigDecimal saldoDisponible,
        BigDecimal montoSolicitado
    ) {
        return new SaldoInsuficienteException(
            String.format(
                "Saldo insuficiente en cuenta %s. Saldo disponible: $%.2f, Monto solicitado: $%.2f",
                numeroCuenta,
                saldoDisponible,
                montoSolicitado
            )
        );
    }
}
