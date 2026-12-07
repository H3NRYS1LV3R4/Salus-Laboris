package com.saluslaboris.api.service;

import com.saluslaboris.api.dto.CampanaDtos.*;
import java.util.List;

public interface CampanaService {
    List<TurnoResponse> cargarNomina(CargarNominaRequest dto, Integer idUsuario);
    List<TurnoResponse> obtenerPorEmpresa(Integer empresaId);
    TurnoResponse atenderTurno(Integer evaluacionId, AtenderTurnoRequest dto, Integer idUsuario);
    TurnoResponse dictaminarTurno(Integer evaluacionId, DictaminarTurnoRequest dto, Integer idUsuario);
    ConsultaTrabajadorResponse consultarEstadoTrabajador(ConsultaTrabajadorRequest dto);
}
