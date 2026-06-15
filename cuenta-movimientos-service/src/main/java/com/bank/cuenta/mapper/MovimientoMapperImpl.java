package com.bank.cuenta.mapper;

import com.bank.cuenta.domain.Movimiento;
import com.bank.cuenta.dto.MovimientoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapperImpl implements MovimientoMapper {

    @Override
    public MovimientoResponseDTO toResponseDTO(Movimiento entity) {
        if (entity == null) {
            return null;
        }

        return MovimientoResponseDTO.builder()
            .id(entity.getId())
            .fecha(entity.getFecha())
            .tipoMovimiento(entity.getTipoMovimiento())
            .valor(entity.getValor())
            .saldo(entity.getSaldo())
            .descripcion(entity.getDescripcion())
            .cuentaId(entity.getCuenta().getId())
            .numeroCuenta(entity.getCuenta().getNumeroCuenta())
            .build();
    }
}
