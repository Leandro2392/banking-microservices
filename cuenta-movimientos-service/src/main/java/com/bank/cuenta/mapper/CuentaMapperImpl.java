package com.bank.cuenta.mapper;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.dto.CuentaRequestDTO;
import com.bank.cuenta.dto.CuentaResponseDTO;
import com.bank.cuenta.dto.CuentaUpdateDTO;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapperImpl implements CuentaMapper {

    @Override
    public Cuenta toEntity(CuentaRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        return Cuenta.builder()
            .numeroCuenta(dto.getNumeroCuenta())
            .tipoCuenta(dto.getTipoCuenta())
            .saldo(dto.getSaldoInicial())
            .estado(dto.getEstado())
            .clienteId(dto.getClienteId())
            .build();
    }

    @Override
    public Cuenta toEntity(CuentaUpdateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Cuenta.builder()
            .numeroCuenta(dto.getNumeroCuenta())
            .tipoCuenta(dto.getTipoCuenta())
            .estado(dto.getEstado())
            .clienteId(dto.getClienteId())
            .build();
    }

    @Override
    public CuentaResponseDTO toResponseDTO(Cuenta entity) {
        if (entity == null) {
            return null;
        }

        return CuentaResponseDTO.builder()
            .id(entity.getId())
            .numeroCuenta(entity.getNumeroCuenta())
            .tipoCuenta(entity.getTipoCuenta())
            .saldo(entity.getSaldo())
            .estado(entity.getEstado())
            .clienteId(entity.getClienteId())
            .build();
    }
}
