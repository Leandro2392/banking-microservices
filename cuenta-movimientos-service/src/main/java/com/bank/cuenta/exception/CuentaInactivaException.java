package com.bank.cuenta.exception;

public class CuentaInactivaException extends RuntimeException {

    public CuentaInactivaException(String mensaje) {
        super(mensaje);
    }

    public static CuentaInactivaException paraMovimiento(String numeroCuenta) {
        return new CuentaInactivaException(
            "No se pueden realizar movimientos en la cuenta " + numeroCuenta + " porque está inactiva"
        );
    }

    public static CuentaInactivaException paraActualizacion(String numeroCuenta) {
        return new CuentaInactivaException(
            "No se puede actualizar la cuenta " + numeroCuenta + " porque está inactiva"
        );
    }
}
