package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import java.util.List;

public interface ProtocoloService {
    PageResponse<ProtocoloResponse> listar(int page, int size);
    List<ProtocoloResponse> listarPorPuesto(Integer idPuesto);
    ProtocoloResponse obtener(Integer id);
    ProtocoloResponse crear(ProtocoloRequest dto, Integer idUsuario);
    ProtocoloResponse actualizar(Integer id, ProtocoloRequest dto, Integer idUsuario);
    ProtocoloResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario);
}
