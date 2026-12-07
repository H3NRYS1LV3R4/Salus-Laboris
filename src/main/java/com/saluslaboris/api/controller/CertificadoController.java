package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.OcupacionalDtos.CertificadoResponse;
import com.saluslaboris.api.dto.OcupacionalDtos.EmitirCertificadoRequest;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.security.UserPrincipal;
import com.saluslaboris.api.service.CertificadoService;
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

import java.util.Map;

@RestController
@RequestMapping("/api/v1/certificados")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAuthority('PAGE:/certificados')")
public class CertificadoController {

    private final CertificadoService certificadoService;

    @GetMapping
    public PageResponse<CertificadoResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "1000") @Min(1) @Max(1000) int size) {
        return certificadoService.listar(page, size);
    }

    @GetMapping("/{id}")
    public CertificadoResponse obtener(@PathVariable @Positive Integer id) {
        return certificadoService.obtener(id);
    }

    @GetMapping("/codigo/{codigo}")
    public CertificadoResponse obtenerPorCodigo(@PathVariable String codigo) {
        return certificadoService.obtenerPorCodigo(codigo);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MEDICO', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CertificadoResponse emitir(
            @Valid @RequestBody EmitirCertificadoRequest dto,
            @AuthenticationPrincipal UserPrincipal actor) {
        return certificadoService.emitir(dto, actor != null ? actor.id() : null);
    }

    @PatchMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('MEDICO', 'ADMIN')")
    public CertificadoResponse anular(
            @PathVariable @Positive Integer id,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal actor) {
        String motivo = body != null ? body.get("motivo") : null;
        return certificadoService.anular(id, motivo, actor != null ? actor.id() : null);
    }
}
