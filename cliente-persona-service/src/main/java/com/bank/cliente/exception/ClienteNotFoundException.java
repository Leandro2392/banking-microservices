package com.bank.cliente.exception;


public class ClienteNotFoundException extends RuntimeException {

    public ClienteNotFoundException(String message) {
        super(message);
    }

    public ClienteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ClienteNotFoundException porId(Long id) {
        return new ClienteNotFoundException("Cliente con ID " + id + " no encontrado");
    }

    public static ClienteNotFoundException porIdentificacion(String identificacion) {
        return new ClienteNotFoundException("Cliente con identificación " + identificacion + " no encontrado");
    }
}
