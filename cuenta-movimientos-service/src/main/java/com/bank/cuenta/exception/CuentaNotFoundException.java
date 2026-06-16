package com.bank.cuenta.exception;

public class CuentaNotFoundException extends RuntimeException {

    public CuentaNotFoundException(String mensaje) {
        super(mensaje);
    }

    public static CuentaNotFoundException porId(Long id) {
        return new CuentaNotFoundException("Cuenta no encontrada con ID: " + id);
    }

    public static CuentaNotFoundException porNumeroCuenta(String numeroCuenta) {
        return new CuentaNotFoundException("Cuenta no encontrada con número: " + numeroCuenta);
    }

    public static CuentaNotFoundException clienteSinCuentas(String clienteId) {
        return new CuentaNotFoundException("El cliente " + clienteId + " no tiene cuentas registradas");
    }
}
