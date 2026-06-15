package com.bank.cuenta.enums;


public enum TipoMovimiento {

    DEBITO("Débito", -1),
    CREDITO("Crédito", 1);

    private final String descripcion;
    private final int multiplicador;  // -1 para débito, +1 para crédito

    TipoMovimiento(String descripcion, int multiplicador) {
        this.descripcion = descripcion;
        this.multiplicador = multiplicador;
    }

    public int getMultiplicador() {
        return multiplicador;
    }
}
