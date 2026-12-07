package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.EstadoRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.EmpresaRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.EmpresaResponse;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.EmpresaService;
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
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'RECEPCIONISTA', 'MEDICO') or hasAuthority('PAGE:/empresas')")
public class EmpresaController {

    private final EmpresaService empresaService;

    @GetMapping
    public PageResponse<EmpresaResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(500) int size) {
        return empresaService.listar(page, size);
    }

    @GetMapping("/activas")
    public List<EmpresaResponse> listarActivas() {
        return empresaService.listarActivas();
    }

    @GetMapping("/{id}")
    public EmpresaResponse obtener(@PathVariable @Positive Integer id) {
        return empresaService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'RECEPCIONISTA')")
    public EmpresaResponse crear(
            @Valid @RequestBody EmpresaRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return empresaService.crear(dto, actor != null ? actor.id() : null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'RECEPCIONISTA')")
    public EmpresaResponse actualizar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EmpresaRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return empresaService.actualizar(id, dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'RECEPCIONISTA')")
    public EmpresaResponse cambiarEstado(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EstadoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return empresaService.cambiarEstado(id, dto.estado(), actor != null ? actor.id() : null);
    }
}
