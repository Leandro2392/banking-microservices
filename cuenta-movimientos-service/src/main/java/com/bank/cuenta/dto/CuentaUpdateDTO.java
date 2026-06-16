package com.bank.cuenta.dto;

import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaUpdateDTO {

    @NotBlank(message = "El número de cuenta es obligatorio")
    @Size(min = 10, max = 20, message = "El número de cuenta debe tener entre 10 y 20 caracteres")
    private String numeroCuenta;

    @NotNull(message = "El tipo de cuenta es obligatorio")
    private TipoCuenta tipoCuenta;

    @NotBlank(message = "El ID del cliente es obligatorio")
    @Size(min = 1, max = 50, message = "El ID del cliente debe tener entre 1 y 50 caracteres")
    private String clienteId;

    private Estado estado;
}
