package com.bank.cuenta.mapper;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.dto.CuentaRequestDTO;
import com.bank.cuenta.dto.CuentaResponseDTO;
import com.bank.cuenta.dto.CuentaUpdateDTO;

public interface CuentaMapper {

    Cuenta toEntity(CuentaRequestDTO dto);

    Cuenta toEntity(CuentaUpdateDTO dto);

    CuentaResponseDTO toResponseDTO(Cuenta entity);
}
