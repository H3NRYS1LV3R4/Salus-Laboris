package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import java.util.List;

public interface TrabajadorService {
    PageResponse<TrabajadorResponse> listar(int page, int size);
    List<TrabajadorResponse> listarPorEmpresa(Integer idEmpresa);
    TrabajadorResponse obtener(Integer id);
    TrabajadorResponse crear(TrabajadorRequest dto, Integer idUsuario);
    TrabajadorResponse actualizar(Integer id, TrabajadorRequest dto, Integer idUsuario);
    TrabajadorResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario);
}
