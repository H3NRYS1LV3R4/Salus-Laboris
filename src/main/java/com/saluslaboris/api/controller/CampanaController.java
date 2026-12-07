package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.CampanaDtos.*;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.CampanaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/campanas")
@RequiredArgsConstructor
@Validated
public class CampanaController {

    private final CampanaService campanaService;

    @PostMapping("/cargar-nomina")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECEPCION', 'RECEPCIONISTA', 'ADMIN', 'ADMINISTRADOR')")
    public List<TurnoResponse> cargarNomina(
            @Valid @RequestBody CargarNominaRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return campanaService.cargarNomina(dto, actor != null ? actor.id() : null);
    }

    @GetMapping("/empresa/{empresaId}")
    @PreAuthorize("hasAnyRole('RECEPCION', 'RECEPCIONISTA', 'MEDICO', 'ADMIN', 'ADMINISTRADOR')")
    public List<TurnoResponse> obtenerPorEmpresa(@PathVariable @Positive Integer empresaId) {
        return campanaService.obtenerPorEmpresa(empresaId);
    }

    @PatchMapping("/evaluacion/{evaluacionId}/atender")
    @PreAuthorize("hasAnyRole('MEDICO', 'ADMIN', 'ADMINISTRADOR')")
    public TurnoResponse atenderTurno(
            @PathVariable @Positive Integer evaluacionId,
            @RequestBody AtenderTurnoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return campanaService.atenderTurno(evaluacionId, dto, actor != null ? actor.id() : null);
    }

    @PostMapping("/evaluacion/{evaluacionId}/dictaminar")
    @PreAuthorize("hasAnyRole('MEDICO', 'ADMIN', 'ADMINISTRADOR')")
    public TurnoResponse dictaminarTurno(
            @PathVariable @Positive Integer evaluacionId,
            @Valid @RequestBody DictaminarTurnoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return campanaService.dictaminarTurno(evaluacionId, dto, actor != null ? actor.id() : null);
    }

    @PostMapping("/consulta-trabajador")
    public ConsultaTrabajadorResponse consultarEstadoTrabajador(@Valid @RequestBody ConsultaTrabajadorRequest dto) {
        return campanaService.consultarEstadoTrabajador(dto);
    }
}
