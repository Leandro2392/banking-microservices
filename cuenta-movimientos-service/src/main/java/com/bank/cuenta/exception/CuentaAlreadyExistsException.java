package com.bank.cuenta.exception;

public class CuentaAlreadyExistsException extends RuntimeException {

    public CuentaAlreadyExistsException(String mensaje) {
        super(mensaje);
    }

    public static CuentaAlreadyExistsException porNumeroCuenta(String numeroCuenta) {
        return new CuentaAlreadyExistsException(
            "Ya existe una cuenta con el número: " + numeroCuenta
        );
    }
}
