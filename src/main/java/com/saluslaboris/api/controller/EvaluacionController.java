package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.OcupacionalDtos.EvaluacionCreateRequest;
import com.saluslaboris.api.dto.OcupacionalDtos.EvaluacionResponse;
import com.saluslaboris.api.dto.OcupacionalDtos.ExamenResultadoUpdate;
import com.saluslaboris.api.dto.OcupacionalDtos.ValidarEvaluacionRequest;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.EvaluacionService;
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
@RequestMapping("/api/v1/evaluaciones")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAuthority('PAGE:/evaluaciones')")
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    @GetMapping
    public PageResponse<EvaluacionResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "1000") @Min(1) @Max(1000) int size) {
        return evaluacionService.listar(page, size);
    }

    @GetMapping("/empresa/{idEmpresa}")
    public List<EvaluacionResponse> listarPorEmpresa(@PathVariable @Positive Integer idEmpresa) {
        return evaluacionService.listarPorEmpresa(idEmpresa);
    }

    @GetMapping("/{id}")
    public EvaluacionResponse obtener(@PathVariable @Positive Integer id) {
        return evaluacionService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluacionResponse crear(
            @Valid @RequestBody EvaluacionCreateRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return evaluacionService.crear(dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/examen-resultado")
    public EvaluacionResponse registrarResultado(
            @Valid @RequestBody ExamenResultadoUpdate dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return evaluacionService.registrarResultadoExamen(dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/completar-examenes")
    public EvaluacionResponse completarExamenes(
            @PathVariable @Positive Integer id,
            @AuthenticationPrincipal UserPrincipal actor) {
        return evaluacionService.completarTodosExamenes(id, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/validar")
    public EvaluacionResponse validar(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody ValidarEvaluacionRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return evaluacionService.validar(id, dto, actor != null ? actor.id() : null);
    }
}
