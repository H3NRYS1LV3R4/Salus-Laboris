package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Evaluacion;
import com.saluslaboris.api.entity.EvaluacionExamen;
import com.saluslaboris.api.entity.Protocolo;
import com.saluslaboris.api.entity.ProtocoloExamen;
import com.saluslaboris.api.entity.Trabajador;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.EvaluacionExamenRepository;
import com.saluslaboris.api.repository.EvaluacionRepository;
import com.saluslaboris.api.repository.ProtocoloRepository;
import com.saluslaboris.api.repository.TrabajadorRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.EvaluacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluacionServiceImpl implements EvaluacionService {
    private final EvaluacionRepository evaluaciones;
    private final EvaluacionExamenRepository evaluacionExamenes;
    private final TrabajadorRepository trabajadores;
    private final ProtocoloRepository protocolos;
    private final UsuarioRepository usuarios;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EvaluacionResponse> listar(int page, int size) {
        Page<Evaluacion> p = evaluaciones.findAllByOrderByIdDesc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listarPorEmpresa(Integer idEmpresa) {
        return evaluaciones.findByTrabajadorEmpresaIdOrderByIdDesc(idEmpresa).stream().map(this::mapToDto).toList();
    }

    @Override
    @Transactional
    public EvaluacionResponse obtener(Integer id) {
        Evaluacion ev = evaluaciones.findById(id)
            .orElseThrow(() -> new BusinessException("Evaluación no encontrada", HttpStatus.NOT_FOUND));

        if (ev.getExamenes().isEmpty() && ev.getProtocolo() != null && ev.getProtocolo().getExamenes() != null && !ev.getProtocolo().getExamenes().isEmpty()) {
            for (ProtocoloExamen pe : ev.getProtocolo().getExamenes()) {
                EvaluacionExamen ee = new EvaluacionExamen();
                ee.setEvaluacion(ev);
                ee.setExamen(pe.getExamen());
                ee.setObligatorio(pe.isObligatorio());
                ee.setEstado("PENDIENTE");
                ee.setUsuarioCreacion(ev.getUsuarioCreacion());
                ev.getExamenes().add(ee);
            }
            ev = evaluaciones.save(ev);
        }

        return mapToDto(ev);
    }

    @Override
    @Transactional
    public EvaluacionResponse crear(EvaluacionCreateRequest dto, Integer idUsuario) {
        Trabajador trabajador = trabajadores.findById(dto.idTrabajador())
            .orElseThrow(() -> new BusinessException("Trabajador no encontrado", HttpStatus.NOT_FOUND));
        Protocolo protocolo = protocolos.findById(dto.idProtocolo())
            .orElseThrow(() -> new BusinessException("Protocolo no encontrado", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        Evaluacion ev = new Evaluacion();
        ev.setTrabajador(trabajador);
        ev.setProtocolo(protocolo);
        ev.setFechaEvaluacion(dto.fechaEvaluacion());
        ev.setEstado("PENDIENTE");
        ev.setObservacion(dto.observacion() != null ? dto.observacion().trim() : null);
        ev.setUsuarioCreacion(user);
        Evaluacion saved = evaluaciones.save(ev);

        // Copiar exámenes del protocolo
        if (protocolo.getExamenes() != null && !protocolo.getExamenes().isEmpty()) {
            for (ProtocoloExamen pe : protocolo.getExamenes()) {
                EvaluacionExamen ee = new EvaluacionExamen();
                ee.setEvaluacion(saved);
                ee.setExamen(pe.getExamen());
                ee.setObligatorio(pe.isObligatorio());
                ee.setEstado("PENDIENTE");
                ee.setUsuarioCreacion(user);
                saved.getExamenes().add(ee);
            }
            evaluaciones.save(saved);
        }
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public EvaluacionResponse registrarResultadoExamen(ExamenResultadoUpdate dto, Integer idUsuario) {
        EvaluacionExamen ee = evaluacionExamenes.findById(dto.idEvaluacionExamen())
            .orElseThrow(() -> new BusinessException("Examen de evaluación no encontrado", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        ee.setEstado(dto.estado().trim().toUpperCase());
        ee.setObservacion(dto.observacion() != null ? dto.observacion().trim() : null);
        ee.setFechaResultado(LocalDateTime.now().withNano(0));
        ee.setUsuarioModificacion(user);
        evaluacionExamenes.save(ee);

        // Si la evaluación estaba pendiente, pasa a EN_PROCESO
        Evaluacion ev = ee.getEvaluacion();
        if ("PENDIENTE".equals(ev.getEstado())) {
            ev.setEstado("EN_PROCESO");
            evaluaciones.save(ev);
        }
        return mapToDto(ev);
    }

    @Override
    @Transactional
    public EvaluacionResponse completarTodosExamenes(Integer idEvaluacion, Integer idUsuario) {
        Evaluacion ev = evaluaciones.findById(idEvaluacion)
            .orElseThrow(() -> new BusinessException("Evaluación no encontrada", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        if (ev.getExamenes().isEmpty() && ev.getProtocolo() != null && ev.getProtocolo().getExamenes() != null) {
            for (ProtocoloExamen pe : ev.getProtocolo().getExamenes()) {
                EvaluacionExamen ee = new EvaluacionExamen();
                ee.setEvaluacion(ev);
                ee.setExamen(pe.getExamen());
                ee.setObligatorio(pe.isObligatorio());
                ee.setEstado("PENDIENTE");
                ee.setUsuarioCreacion(ev.getUsuarioCreacion());
                ev.getExamenes().add(ee);
            }
        }

        for (EvaluacionExamen ee : ev.getExamenes()) {
            ee.setEstado("COMPLETADO");
            if (ee.getObservacion() == null || ee.getObservacion().isBlank()) {
                ee.setObservacion("Sin hallazgos patológicos. Parámetros normales.");
            }
            ee.setFechaResultado(LocalDateTime.now().withNano(0));
            ee.setUsuarioModificacion(user);
        }
        ev.setEstado("EN_PROCESO");
        return mapToDto(evaluaciones.save(ev));
    }

    @Override
    @Transactional
    public EvaluacionResponse validar(Integer idEvaluacion, ValidarEvaluacionRequest dto, Integer idUsuario) {
        Evaluacion ev = evaluaciones.findById(idEvaluacion)
            .orElseThrow(() -> new BusinessException("Evaluación no encontrada", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario)
            .orElseThrow(() -> new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        // Verificar que no existan exámenes obligatorios pendientes de evaluación
        boolean pendientes = ev.getExamenes().stream()
            .anyMatch(ee -> ee.isObligatorio() && ("PENDIENTE".equalsIgnoreCase(ee.getEstado()) || ee.getEstado() == null));

        String estadoFinal = dto.estadoFinal().trim().toUpperCase();
        if ("FINALIZADA".equals(estadoFinal)) {
            estadoFinal = "FINALIZADO";
        } else if ("OBSERVADA".equals(estadoFinal)) {
            estadoFinal = "OBSERVADO";
        }

        if (pendientes && "FINALIZADO".equalsIgnoreCase(estadoFinal)) {
            throw new BusinessException("No se puede finalizar la evaluación porque existen exámenes obligatorios pendientes de resultado.", HttpStatus.BAD_REQUEST);
        }

        ev.setEstado(estadoFinal);
        if (dto.observacion() != null && !dto.observacion().isBlank()) {
            ev.setObservacion(dto.observacion().trim());
        }
        ev.setUsuarioValidador(user);
        ev.setFechaValidacion(LocalDateTime.now().withNano(0));
        ev.setUsuarioModificacion(user);

        return mapToDto(evaluaciones.save(ev));
    }

    private EvaluacionResponse mapToDto(Evaluacion ev) {
        String trabajadorNombre = ev.getTrabajador().getPersona().getNombres() + " " +
            ev.getTrabajador().getPersona().getApellidoPaterno();
        String validador = ev.getUsuarioValidador() != null ?
            ev.getUsuarioValidador().getPersona().getNombres() + " " + ev.getUsuarioValidador().getPersona().getApellidoPaterno() : null;

        List<EvaluacionExamenResponse> examenesList = new ArrayList<>();
        if (ev.getExamenes() != null) {
            for (EvaluacionExamen ee : ev.getExamenes()) {
                examenesList.add(new EvaluacionExamenResponse(
                    ee.getId(),
                    ee.getExamen().getId(),
                    ee.getExamen().getNombre(),
                    ee.isObligatorio(),
                    ee.getEstado(),
                    ee.getObservacion(),
                    ee.getFechaResultado()
                ));
            }
        }

        return new EvaluacionResponse(
            ev.getId(),
            ev.getTrabajador().getId(),
            trabajadorNombre.trim(),
            ev.getTrabajador().getPersona().getTipoDocumento() + ": " + ev.getTrabajador().getPersona().getNroDocumento(),
            ev.getTrabajador().getEmpresa().getRazonSocial(),
            ev.getTrabajador().getPuesto().getNombre(),
            ev.getProtocolo().getId(),
            ev.getProtocolo().getNombre(),
            ev.getFechaEvaluacion(),
            ev.getEstado(),
            ev.getObservacion(),
            validador,
            ev.getFechaValidacion(),
            examenesList
        );
    }
}
