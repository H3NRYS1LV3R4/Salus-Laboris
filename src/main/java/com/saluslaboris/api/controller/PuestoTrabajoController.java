package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.EstadoRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.PuestoRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.PuestoResponse;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.PuestoTrabajoService;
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
@RequestMapping("/api/v1/puestos")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAuthority('PAGE:/puestos')")
public class PuestoTrabajoController {

    private final PuestoTrabajoService puestoService;

    @GetMapping
    public PageResponse<PuestoResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(500) int size) {
        return puestoService.listar(page, size);
    }

    @GetMapping("/empresa/{idEmpresa}")
    public List<PuestoResponse> listarPorEmpresa(@PathVariable @Positive Integer idEmpresa) {
        return puestoService.listarPorEmpresa(idEmpresa);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PuestoResponse crear(
            @Valid @RequestBody PuestoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return puestoService.crear(dto, actor != null ? actor.id() : null);
    }

    @PutMapping("/{id}")
    public PuestoResponse actualizar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody PuestoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return puestoService.actualizar(id, dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/estado")
    public PuestoResponse cambiarEstado(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EstadoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return puestoService.cambiarEstado(id, dto.estado(), actor != null ? actor.id() : null);
    }
}
