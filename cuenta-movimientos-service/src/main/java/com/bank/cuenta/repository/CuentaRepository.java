package com.bank.cuenta.repository;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);

    boolean existsByNumeroCuenta(String numeroCuenta);

    List<Cuenta> findByClienteId(String clienteId);

    List<Cuenta> findByEstado(Estado estado);

    List<Cuenta> findByTipoCuenta(TipoCuenta tipoCuenta);
}
