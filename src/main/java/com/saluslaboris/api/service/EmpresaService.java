package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;

public interface EmpresaService {
    PageResponse<EmpresaResponse> listar(int page, int size);
    java.util.List<EmpresaResponse> listarActivas();
    EmpresaResponse obtener(Integer id);
    EmpresaResponse crear(EmpresaRequest dto, Integer idUsuario);
    EmpresaResponse actualizar(Integer id, EmpresaRequest dto, Integer idUsuario);
    EmpresaResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario);
}
