package com.bank.cuenta.service;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.exception.CuentaAlreadyExistsException;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.exception.CuentaNotFoundException;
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
import java.util.List;
import com.bank.cuenta.enums.Estado;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    @Override
    public Cuenta crearCuenta(Cuenta cuenta) {
        log.info("Creando cuenta con número: {}", cuenta.getNumeroCuenta());

        if (cuentaRepository.existsByNumeroCuenta(cuenta.getNumeroCuenta())) {
            log.warn("Intento de crear cuenta duplicada: {}", cuenta.getNumeroCuenta());
            throw CuentaAlreadyExistsException.porNumeroCuenta(cuenta.getNumeroCuenta());
        }

        if (cuenta.getSaldo().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        }

        if (cuenta.getEstado() == null) {
            cuenta.setEstado(Estado.ACTIVO);
        }

        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);
        log.info("Cuenta creada exitosamente con ID: {}", cuentaGuardada.getId());

        return cuentaGuardada;
    }

    @Override
    @Transactional(readOnly = true)
    public Cuenta obtenerCuentaPorId(Long id) {
        log.debug("Buscando cuenta por ID: {}", id);
        return cuentaRepository.findById(id)
            .orElseThrow(() -> CuentaNotFoundException.porId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Cuenta obtenerCuentaPorNumero(String numeroCuenta) {
        log.debug("Buscando cuenta por número: {}", numeroCuenta);
        return cuentaRepository.findByNumeroCuenta(numeroCuenta)
            .orElseThrow(() -> CuentaNotFoundException.porNumeroCuenta(numeroCuenta));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> obtenerTodasLasCuentas() {
        log.debug("Obteniendo todas las cuentas");
        return cuentaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> obtenerCuentasPorCliente(String clienteId) {
        log.debug("Obteniendo cuentas del cliente: {}", clienteId);
        return cuentaRepository.findByClienteId(clienteId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> obtenerCuentasPorEstado(Estado estado) {
        log.debug("Obteniendo cuentas por estado: {}", estado);
        return cuentaRepository.findByEstado(estado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> obtenerCuentasPorTipo(TipoCuenta tipoCuenta) {
        log.debug("Obteniendo cuentas por tipo: {}", tipoCuenta);
        return cuentaRepository.findByTipoCuenta(tipoCuenta);
    }

    @Override
    public Cuenta actualizarCuenta(Long id, Cuenta cuentaActualizada) {
        log.info("Actualizando cuenta con ID: {}", id);

        Cuenta cuentaExistente = obtenerCuentaPorId(id);

        if (!cuentaExistente.getNumeroCuenta().equals(cuentaActualizada.getNumeroCuenta())) {
            throw new IllegalArgumentException("No se puede modificar el número de cuenta");
        }

        if (cuentaActualizada.getSaldo() != null && !cuentaExistente.getSaldo().equals(cuentaActualizada.getSaldo())) {
            throw new IllegalArgumentException(
                "No se puede modificar el saldo directamente. Use movimientos (débitos/créditos)"
            );
        }

        cuentaExistente.setTipoCuenta(cuentaActualizada.getTipoCuenta());
        cuentaExistente.setEstado(cuentaActualizada.getEstado());
        cuentaExistente.setClienteId(cuentaActualizada.getClienteId());

        Cuenta cuentaGuardada = cuentaRepository.save(cuentaExistente);
        log.info("Cuenta actualizada exitosamente: {}", id);

        return cuentaGuardada;
    }

    @Override
    public Cuenta cambiarEstadoCuenta(Long id, Estado nuevoEstado) {
        log.info("Cambiando estado de cuenta {} a: {}", id, nuevoEstado);

        Cuenta cuenta = obtenerCuentaPorId(id);
        cuenta.setEstado(nuevoEstado);

        Cuenta cuentaActualizada = cuentaRepository.save(cuenta);
        log.info("Estado cambiado exitosamente");

        return cuentaActualizada;
    }

    @Override
    public void eliminarCuenta(Long id) {
        log.info("Eliminando cuenta con ID: {}", id);

        Cuenta cuenta = obtenerCuentaPorId(id);

        if (movimientoRepository.existsByCuentaId(id)) {
            throw new IllegalStateException(
                "No se puede eliminar la cuenta " + cuenta.getNumeroCuenta() +
                " porque tiene movimientos registrados"
            );
        }

        if (cuenta.getSaldo().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                "No se puede eliminar la cuenta " + cuenta.getNumeroCuenta() +
                " porque tiene saldo: $" + cuenta.getSaldo()
            );
        }

        cuentaRepository.delete(cuenta);
        log.info("Cuenta eliminada exitosamente: {}", cuenta.getNumeroCuenta());
    }
}
