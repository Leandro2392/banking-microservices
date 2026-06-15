package com.bank.cuenta.repository;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CuentaRepositoryTest {

    @Autowired
    private CuentaRepository cuentaRepository;

    @Test
    void guardarCuenta() {
        Cuenta cuenta = Cuenta.builder()
            .numeroCuenta("1234567890")
            .tipoCuenta(TipoCuenta.AHORROS)
            .saldo(BigDecimal.valueOf(1000))
            .estado(Estado.ACTIVO)
            .clienteId("CLI001")
            .build();

        Cuenta saved = cuentaRepository.save(cuenta);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNumeroCuenta()).isEqualTo("1234567890");
    }

    @Test
    void cuentaPorId() {
        Cuenta cuenta = cuentaRepository.save(Cuenta.builder()
            .numeroCuenta("1234567890")
            .tipoCuenta(TipoCuenta.CORRIENTE)
            .saldo(BigDecimal.valueOf(500))
            .estado(Estado.ACTIVO)
            .clienteId("CLI001")
            .build());

        Optional<Cuenta> found = cuentaRepository.findById(cuenta.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getNumeroCuenta()).isEqualTo("1234567890");
    }

    @Test
    void findByNumeroCuenta() {
        cuentaRepository.save(Cuenta.builder()
            .numeroCuenta("9998881234")
            .tipoCuenta(TipoCuenta.AHORROS)
            .saldo(BigDecimal.valueOf(2000))
            .estado(Estado.ACTIVO)
            .clienteId("CLI002")
            .build());

        Optional<Cuenta> found = cuentaRepository.findByNumeroCuenta("9998881234");

        assertThat(found).isPresent();
    }

    @Test
    void cuentasPorCliente() {
        cuentaRepository.save(Cuenta.builder()
            .numeroCuenta("1111111111")
            .tipoCuenta(TipoCuenta.AHORROS)
            .saldo(BigDecimal.ZERO)
            .estado(Estado.ACTIVO)
            .clienteId("CLI999")
            .build());

        cuentaRepository.save(Cuenta.builder()
            .numeroCuenta("2222222222")
            .tipoCuenta(TipoCuenta.CORRIENTE)
            .saldo(BigDecimal.ZERO)
            .estado(Estado.ACTIVO)
            .clienteId("CLI999")
            .build());

        List<Cuenta> cuentas = cuentaRepository.findByClienteId("CLI999");

        assertThat(cuentas).hasSize(2);
    }

    @Test
    void findByActivoActivo() {
        cuentaRepository.save(Cuenta.builder()
            .numeroCuenta("3333333333")
            .tipoCuenta(TipoCuenta.AHORROS)
            .saldo(BigDecimal.ZERO)
            .estado(Estado.ACTIVO)
            .clienteId("CLI001")
            .build());

        List<Cuenta> activas = cuentaRepository.findByEstado(Estado.ACTIVO);

        assertThat(activas).isNotEmpty();
        assertThat(activas).allMatch(cuenta -> cuenta.getEstado() == Estado.ACTIVO);
    }
}
