package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import java.util.List;

public interface PuestoTrabajoService {
    PageResponse<PuestoResponse> listar(int page, int size);
    List<PuestoResponse> listarPorEmpresa(Integer idEmpresa);
    PuestoResponse crear(PuestoRequest dto, Integer idUsuario);
    PuestoResponse actualizar(Integer id, PuestoRequest dto, Integer idUsuario);
    PuestoResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario);
}
