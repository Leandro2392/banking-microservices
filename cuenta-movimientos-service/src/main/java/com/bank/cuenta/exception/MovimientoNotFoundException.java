package com.bank.cuenta.exception;

public class MovimientoNotFoundException extends RuntimeException {

    public MovimientoNotFoundException(String mensaje) {
        super(mensaje);
    }

    public static MovimientoNotFoundException porId(Long id) {
        return new MovimientoNotFoundException("Movimiento no encontrado con ID: " + id);
    }
}
