package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.EstadoRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.TrabajadorRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.TrabajadorResponse;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.TrabajadorService;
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
@RequestMapping("/api/v1/trabajadores")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAuthority('PAGE:/trabajadores')")
public class TrabajadorController {

    private final TrabajadorService trabajadorService;

    @GetMapping
    public PageResponse<TrabajadorResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(500) int size) {
        return trabajadorService.listar(page, size);
    }

    @GetMapping("/empresa/{idEmpresa}")
    public List<TrabajadorResponse> listarPorEmpresa(@PathVariable @Positive Integer idEmpresa) {
        return trabajadorService.listarPorEmpresa(idEmpresa);
    }

    @GetMapping("/{id}")
    public TrabajadorResponse obtener(@PathVariable @Positive Integer id) {
        return trabajadorService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrabajadorResponse crear(
            @Valid @RequestBody TrabajadorRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return trabajadorService.crear(dto, actor != null ? actor.id() : null);
    }

    @PutMapping("/{id}")
    public TrabajadorResponse actualizar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody TrabajadorRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return trabajadorService.actualizar(id, dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/estado")
    public TrabajadorResponse cambiarEstado(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EstadoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return trabajadorService.cambiarEstado(id, dto.estado(), actor != null ? actor.id() : null);
    }
}
