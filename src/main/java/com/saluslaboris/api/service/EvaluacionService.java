package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import java.util.List;

public interface EvaluacionService {
    PageResponse<EvaluacionResponse> listar(int page, int size);
    List<EvaluacionResponse> listarPorEmpresa(Integer idEmpresa);
    EvaluacionResponse obtener(Integer id);
    EvaluacionResponse crear(EvaluacionCreateRequest dto, Integer idUsuario);
    EvaluacionResponse registrarResultadoExamen(ExamenResultadoUpdate dto, Integer idUsuario);
    EvaluacionResponse completarTodosExamenes(Integer idEvaluacion, Integer idUsuario);
    EvaluacionResponse validar(Integer idEvaluacion, ValidarEvaluacionRequest dto, Integer idUsuario);
}
