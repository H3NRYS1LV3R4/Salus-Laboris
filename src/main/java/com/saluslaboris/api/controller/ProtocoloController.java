package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.EstadoRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.ProtocoloRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.ProtocoloResponse;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.ProtocoloService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/protocolos")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'MEDICO')")
public class ProtocoloController {

    private final ProtocoloService protocoloService;

    @GetMapping
    public PageResponse<ProtocoloResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(500) int size) {
        return protocoloService.listar(page, size);
    }

    @GetMapping("/puesto/{idPuesto}")
    public List<ProtocoloResponse> listarPorPuesto(@PathVariable @Positive Integer idPuesto) {
        return protocoloService.listarPorPuesto(idPuesto);
    }

    @GetMapping("/{id}")
    public ProtocoloResponse obtener(@PathVariable @Positive Integer id) {
        return protocoloService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProtocoloResponse crear(
            @Valid @RequestBody ProtocoloRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return protocoloService.crear(dto, actor != null ? actor.id() : null);
    }

    @PutMapping("/{id}")
    public ProtocoloResponse actualizar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody ProtocoloRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return protocoloService.actualizar(id, dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/estado")
    public ProtocoloResponse cambiarEstado(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EstadoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return protocoloService.cambiarEstado(id, dto.estado(), actor != null ? actor.id() : null);
    }
}
