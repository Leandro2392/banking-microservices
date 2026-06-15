package com.bank.cliente.exception;


public class ClienteAlreadyExistsException extends RuntimeException {


    public ClienteAlreadyExistsException(String message) {
        super(message);
    }

    public ClienteAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ClienteAlreadyExistsException porIdentificacion(String identificacion) {
        return new ClienteAlreadyExistsException(
            "Ya existe un cliente con la identificación: " + identificacion
        );
    }
}
