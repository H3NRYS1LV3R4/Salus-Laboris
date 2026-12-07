package com.saluslaboris.api.controller;

import com.saluslaboris.api.dto.*;
import com.saluslaboris.api.service.*;
import com.saluslaboris.api.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR') or hasAuthority('PAGE:/usuarios')")
public class UsuarioController {

    private final UsuarioService usuarios;
    @GetMapping
    public PageResponse<UsuarioDtos.Response> listar(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                  @RequestParam(defaultValue = "20") @Min(1) @Max(500) int size) {
        return usuarios.listar(page, size);
    }
    @GetMapping("/{id}")
    public UsuarioDtos.Response obtener(@PathVariable @Positive Integer id) { return usuarios.obtener(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDtos.Response crear(@Valid @RequestBody UsuarioDtos.CreateRequest dto) { return usuarios.crear(dto); }
    @PutMapping("/{id}")
    public UsuarioDtos.Response actualizar(@PathVariable @Positive Integer id, @Valid @RequestBody UsuarioDtos.UpdateRequest dto,
                                        @AuthenticationPrincipal UserPrincipal actor) {
        return usuarios.actualizar(id, dto, actor.id());
    }
    @PatchMapping("/{id}/estado")
    public UsuarioDtos.Response estado(@PathVariable @Positive Integer id, @Valid @RequestBody EstadoRequest dto,
                                    @AuthenticationPrincipal UserPrincipal actor) {
        return usuarios.cambiarEstado(id, dto.estado(), actor.id());
    }
    @PutMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(@PathVariable @Positive Integer id, @Valid @RequestBody UsuarioDtos.PasswordRequest dto) {
        usuarios.cambiarPassword(id, dto);
    }

}
