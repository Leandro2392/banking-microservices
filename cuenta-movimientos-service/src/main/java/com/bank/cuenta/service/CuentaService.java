package com.bank.cuenta.service;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;

import java.util.List;

public interface CuentaService {

    Cuenta crearCuenta(Cuenta cuenta);

    Cuenta obtenerCuentaPorId(Long id);

    Cuenta obtenerCuentaPorNumero(String numeroCuenta);

    List<Cuenta> obtenerTodasLasCuentas();

    List<Cuenta> obtenerCuentasPorCliente(String clienteId);

    List<Cuenta> obtenerCuentasPorEstado(Estado estado);

    List<Cuenta> obtenerCuentasPorTipo(TipoCuenta tipoCuenta);

    Cuenta actualizarCuenta(Long id, Cuenta cuentaActualizada);

    Cuenta cambiarEstadoCuenta(Long id, Estado nuevoEstado);

    void eliminarCuenta(Long id);
}
