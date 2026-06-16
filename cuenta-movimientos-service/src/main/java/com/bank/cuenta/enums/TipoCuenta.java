package com.bank.cuenta.enums;

public enum TipoCuenta {

    CORRIENTE("Corriente"),
    AHORROS("Ahorros");

    private final String descripcion;

    TipoCuenta(String descripcion) {
        this.descripcion = descripcion;
    }
}
