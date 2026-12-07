package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.EstadoRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.ExamenRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.ExamenResponse;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.ExamenService;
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
@RequestMapping("/api/v1/examenes")
@RequiredArgsConstructor
@Validated
public class ExamenController {

    private final ExamenService examenService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR')")
    public PageResponse<ExamenResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(500) int size) {
        return examenService.listar(page, size);
    }

    @GetMapping("/activos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'MEDICO')")
    public List<ExamenResponse> listarActivos() {
        return examenService.listarActivos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR')")
    public ExamenResponse crear(
            @Valid @RequestBody ExamenRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return examenService.crear(dto, actor != null ? actor.id() : null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR')")
    public ExamenResponse actualizar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody ExamenRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return examenService.actualizar(id, dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR')")
    public ExamenResponse cambiarEstado(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EstadoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return examenService.cambiarEstado(id, dto.estado(), actor != null ? actor.id() : null);
    }
}
