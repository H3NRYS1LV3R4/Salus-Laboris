package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import java.util.List;

public interface ExamenService {
    PageResponse<ExamenResponse> listar(int page, int size);
    List<ExamenResponse> listarActivos();
    ExamenResponse crear(ExamenRequest dto, Integer idUsuario);
    ExamenResponse actualizar(Integer id, ExamenRequest dto, Integer idUsuario);
    ExamenResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario);
}
