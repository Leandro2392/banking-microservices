package com.bank.cuenta.controller;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.dto.CuentaRequestDTO;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.dto.CuentaResponseDTO;
import com.bank.cuenta.dto.CuentaUpdateDTO;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.enums.TipoCuenta;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.mapper.CuentaMapper;
import com.bank.cuenta.enums.Estado;
import com.bank.cuenta.service.CuentaService;
import com.bank.cuenta.enums.Estado;
import jakarta.validation.Valid;
import com.bank.cuenta.enums.Estado;
import lombok.RequiredArgsConstructor;
import com.bank.cuenta.enums.Estado;
import lombok.extern.slf4j.Slf4j;
import com.bank.cuenta.enums.Estado;
import org.springframework.http.HttpStatus;
import com.bank.cuenta.enums.Estado;
import org.springframework.http.ResponseEntity;
import com.bank.cuenta.enums.Estado;
import org.springframework.web.bind.annotation.*;
import com.bank.cuenta.enums.Estado;

import java.util.List;
import com.bank.cuenta.enums.Estado;
import java.util.stream.Collectors;
import com.bank.cuenta.enums.Estado;

@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
@Slf4j
public class CuentaController {

    private final CuentaService cuentaService;
    private final CuentaMapper cuentaMapper;

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> crearCuenta(@Valid @RequestBody CuentaRequestDTO requestDTO){
        log.info("Creando cuenta: {}", requestDTO.getNumeroCuenta());

        Cuenta cuenta = cuentaMapper.toEntity(requestDTO);
        Cuenta cuentaCreada = cuentaService.crearCuenta(cuenta);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(cuentaMapper.toResponseDTO(cuentaCreada));
    }

    @GetMapping
    public ResponseEntity<List<CuentaResponseDTO>> obtenerTodasLasCuentas() {
        log.info("Obteniendo todas las cuentas");

        List<CuentaResponseDTO> cuentas = cuentaService.obtenerTodasLasCuentas().stream()
            .map(cuentaMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> obtenerCuentaPorId(@PathVariable Long id) {
        log.info("Obteniendo cuenta por ID {}", id);

        Cuenta cuenta = cuentaService.obtenerCuentaPorId(id);
        return ResponseEntity.ok(cuentaMapper.toResponseDTO(cuenta));
    }

    @GetMapping("/numero/{numeroCuenta}")
    public ResponseEntity<CuentaResponseDTO> obtenerCuentaPorNumero(@PathVariable String numeroCuenta){
        log.info("Obteniendo cuenta número {}", numeroCuenta);

        Cuenta cuenta = cuentaService.obtenerCuentaPorNumero(numeroCuenta);
        return ResponseEntity.ok(cuentaMapper.toResponseDTO(cuenta));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasPorCliente(@PathVariable String clienteId){
        log.info("Obteniendo cuentas del cliente {}", clienteId);

        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasPorCliente(clienteId).stream()
            .map(cuentaMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/activas")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasActivas() {
        log.info("Obteneiendo cuentas activas");

        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasPorEstado(Estado.ACTIVO).stream()
            .map(cuentaMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasPorTipo(@PathVariable TipoCuenta tipo){
        log.info("Obteniendo cuentas de tipo {}", tipo);

        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasPorTipo(tipo).stream()
            .map(cuentaMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(cuentas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> actualizarCuenta(@PathVariable Long id, @Valid @RequestBody CuentaUpdateDTO updateDTO){
        log.info("Actualizando cuenta {}", id);

        Cuenta cuentaActualizada = cuentaMapper.toEntity(updateDTO);
        Cuenta cuenta = cuentaService.actualizarCuenta(id, cuentaActualizada);

        return ResponseEntity.ok(cuentaMapper.toResponseDTO(cuenta));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<CuentaResponseDTO> cambiarEstadoCuenta(@PathVariable Long id, @RequestParam Estado estado){
        log.info("Cambiando estado de cuenta {} a {}", id, estado);

        Cuenta cuenta = cuentaService.cambiarEstadoCuenta(id, estado);
        return ResponseEntity.ok(cuentaMapper.toResponseDTO(cuenta));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCuenta(@PathVariable Long id) {
        log.info("Eliminando cuenta {}", id);

        cuentaService.eliminarCuenta(id);
        return ResponseEntity.noContent().build();
    }
}
