package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.CertificadoResponse;
import com.saluslaboris.api.dto.OcupacionalDtos.EmitirCertificadoRequest;
import com.saluslaboris.api.dto.PageResponse;

public interface CertificadoService {
    PageResponse<CertificadoResponse> listar(int page, int size);
    CertificadoResponse obtener(Integer id);
    CertificadoResponse obtenerPorCodigo(String codigo);
    CertificadoResponse emitir(EmitirCertificadoRequest dto, Integer idUsuario);
    CertificadoResponse anular(Integer id, String motivo, Integer idUsuario);
}
