package com.bank.cuenta.mapper;

import com.bank.cuenta.domain.Movimiento;
import com.bank.cuenta.dto.MovimientoResponseDTO;

public interface MovimientoMapper {

    MovimientoResponseDTO toResponseDTO(Movimiento entity);
}
