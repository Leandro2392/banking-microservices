package com.bank.cuenta.controller;

import com.bank.cuenta.domain.Movimiento;
import com.bank.cuenta.dto.MovimientoRequestDTO;
import com.bank.cuenta.dto.MovimientoResponseDTO;
import com.bank.cuenta.mapper.MovimientoMapper;
import com.bank.cuenta.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MovimientoController {

    private final MovimientoService movimientoService;
    private final MovimientoMapper movimientoMapper;

    @PostMapping
    public ResponseEntity<MovimientoResponseDTO> registrarMovimiento(@Valid @RequestBody MovimientoRequestDTO requestDTO){
        Movimiento movimiento = movimientoService.registrarMovimiento(
            requestDTO.getCuentaId(),
            requestDTO.getTipoMovimiento(),
            requestDTO.getValor(),
            requestDTO.getDescripcion()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(movimientoMapper.toResponseDTO(movimiento));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> obtenerMovimientoPorId(@PathVariable Long id) {
        log.info("Obteneniendo movimiento ID {}", id);

        Movimiento movimiento = movimientoService.obtenerMovimientoPorId(id);
        return ResponseEntity.ok(movimientoMapper.toResponseDTO(movimiento));
    }

    @GetMapping("/cuenta/{cuentaId}")
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerMovimientosPorCuenta(@PathVariable Long cuentaId){
        log.info("Movimientos de la cuenta {}", cuentaId);

        List<MovimientoResponseDTO> movimientos = movimientoService
            .obtenerMovimientosPorCuenta(cuentaId).stream()
            .map(movimientoMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/cuenta/{cuentaId}/recientes")
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerUltimosMovimientos(@PathVariable Long cuentaId){
        log.info("movimientos recientes cuenta: {}", cuentaId);

        List<MovimientoResponseDTO> movimientos = movimientoService
            .obtenerUltimosMovimientos(cuentaId).stream()
            .map(movimientoMapper::toResponseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(movimientos);
    }
}
