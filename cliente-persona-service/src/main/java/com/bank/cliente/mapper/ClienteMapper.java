package com.bank.cliente.mapper;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.dto.ClienteRequestDTO;
import com.bank.cliente.dto.ClienteResponseDTO;

public interface ClienteMapper {

    Cliente toEntity(ClienteRequestDTO dto);

    ClienteResponseDTO toResponseDTO(Cliente entity);
}
