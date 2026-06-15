package com.bank.cuenta.service;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.domain.Movimiento;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoMovimiento;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.exception.CuentaInactivaException;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.exception.CuentaNotFoundException;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.exception.MovimientoNotFoundException;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.exception.SaldoInsuficienteException;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.repository.CuentaRepository;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.repository.MovimientoRepository;
import com.bank.cuenta.enums.Estado;
import lombok.RequiredArgsConstructor;
import com.bank.cuenta.enums.Estado;
import lombok.extern.slf4j.Slf4j;
import com.bank.cuenta.enums.Estado;
import org.springframework.stereotype.Service;
import com.bank.cuenta.enums.Estado;
import org.springframework.transaction.annotation.Transactional;
import com.bank.cuenta.enums.Estado;

import java.math.BigDecimal;
import com.bank.cuenta.enums.Estado;
import java.time.LocalDateTime;
import com.bank.cuenta.enums.Estado;
import java.util.List;
import com.bank.cuenta.enums.Estado;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    @Override
    public Movimiento registrarMovimiento(Long cuentaId, TipoMovimiento tipoMovimiento,
                                         BigDecimal valor, String descripcion) {
        log.info("Registrando movimiento {} de ${} en cuenta ID: {}",
            tipoMovimiento, valor, cuentaId);

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El valor del movimiento debe ser mayor a 0");
        }

        Cuenta cuenta = cuentaRepository.findById(cuentaId)
            .orElseThrow(() -> CuentaNotFoundException.porId(cuentaId));

        if (cuenta.getEstado() == Estado.INACTIVO) {
            log.warn("Intento de movimiento en cuenta inactiva: {}", cuenta.getNumeroCuenta());
            throw CuentaInactivaException.paraMovimiento(cuenta.getNumeroCuenta());
        }

        BigDecimal saldoAnterior = cuenta.getSaldo();

        if (tipoMovimiento == TipoMovimiento.DEBITO) {
            if (!cuenta.tieneSaldoSuficiente(valor)) {
                log.warn("Saldo insuficiente en cuenta {}: disponible=${}, solicitado=${}",
                    cuenta.getNumeroCuenta(), saldoAnterior, valor);
                throw SaldoInsuficienteException.detalles(
                    cuenta.getNumeroCuenta(), saldoAnterior, valor
                );
            }
        }

        Movimiento movimiento = Movimiento.builder()
            .fecha(LocalDateTime.now())
            .tipoMovimiento(tipoMovimiento)
            .valor(valor)
            .descripcion(descripcion)
            .cuenta(cuenta)
            .build();

        BigDecimal saldoResultante = movimiento.calcularSaldoResultante(saldoAnterior);
        movimiento.setSaldo(saldoResultante);

        cuenta.actualizarSaldo(valor, tipoMovimiento);

        Movimiento movimientoGuardado = movimientoRepository.save(movimiento);

        log.info("Movimiento registrado exitosamente. ID: {}, Saldo anterior: ${}, Saldo nuevo: ${}",
            movimientoGuardado.getId(), saldoAnterior, saldoResultante);

        return movimientoGuardado;
    }

    @Override
    @Transactional(readOnly = true)
    public Movimiento obtenerMovimientoPorId(Long id) {
        log.debug("Buscando movimiento por ID: {}", id);
        return movimientoRepository.findById(id)
            .orElseThrow(() -> MovimientoNotFoundException.porId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movimiento> obtenerMovimientosPorCuenta(Long cuentaId) {
        log.debug("Obteniendo movimientos de cuenta ID: {}", cuentaId);

        if (!cuentaRepository.existsById(cuentaId)) {
            throw CuentaNotFoundException.porId(cuentaId);
        }

        return movimientoRepository.findByCuentaIdOrderByFechaDesc(cuentaId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movimiento> obtenerMovimientosPorCuentaYFechas(Long cuentaId, LocalDateTime fechaInicio, LocalDateTime fechaFin){
        log.debug("Obteniendo movimientos de cuenta {} entre {} y {}", cuentaId, fechaInicio, fechaFin);

        if (!cuentaRepository.existsById(cuentaId)) {
            throw CuentaNotFoundException.porId(cuentaId);
        }

        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        return movimientoRepository.findByCuentaIdAndFechaBetween(cuentaId, fechaInicio, fechaFin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movimiento> obtenerUltimosMovimientos(Long cuentaId){
        log.debug("Obteniendo últimos 10 movimientos de cuenta ID: {}", cuentaId);

        if (!cuentaRepository.existsById(cuentaId)) {
            throw CuentaNotFoundException.porId(cuentaId);
        }

        return movimientoRepository.findTop10ByCuentaIdOrderByFechaDesc(cuentaId);
    }
}
