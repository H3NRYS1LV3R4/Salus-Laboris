package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Examen;
import com.saluslaboris.api.entity.Protocolo;
import com.saluslaboris.api.entity.ProtocoloExamen;
import com.saluslaboris.api.entity.PuestoTrabajo;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.ExamenRepository;
import com.saluslaboris.api.repository.ProtocoloExamenRepository;
import com.saluslaboris.api.repository.ProtocoloRepository;
import com.saluslaboris.api.repository.PuestoTrabajoRepository;
import com.saluslaboris.api.entity.Evaluacion;
import com.saluslaboris.api.entity.EvaluacionExamen;
import com.saluslaboris.api.repository.EvaluacionExamenRepository;
import com.saluslaboris.api.repository.EvaluacionRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.ProtocoloService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProtocoloServiceImpl implements ProtocoloService {
    private final ProtocoloRepository protocolos;
    private final ProtocoloExamenRepository protocoloExamenes;
    private final PuestoTrabajoRepository puestos;
    private final ExamenRepository examenes;
    private final UsuarioRepository usuarios;
    private final EvaluacionRepository evaluacionRepository;
    private final EvaluacionExamenRepository evaluacionExamenRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProtocoloResponse> listar(int page, int size) {
        Page<Protocolo> p = protocolos.findAllByOrderByNombreAsc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProtocoloResponse> listarPorPuesto(Integer idPuesto) {
        return protocolos.findByPuestoIdAndEstadoTrue(idPuesto).stream().map(this::mapToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProtocoloResponse obtener(Integer id) {
        return protocolos.findById(id).map(this::mapToDto)
            .orElseThrow(() -> new BusinessException("Protocolo no encontrado", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public ProtocoloResponse crear(ProtocoloRequest dto, Integer idUsuario) {
        PuestoTrabajo puesto = puestos.findById(dto.idPuesto())
            .orElseThrow(() -> new BusinessException("Puesto de trabajo no encontrado", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        Protocolo p = new Protocolo();
        p.setPuesto(puesto);
        p.setNombre(dto.nombre().trim());
        p.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        p.setUsuarioCreacion(user);
        Protocolo saved = protocolos.save(p);

        if (dto.examenes() != null) {
            for (ProtocoloExamenItem item : dto.examenes()) {
                Examen ex = examenes.findById(item.idExamen()).orElse(null);
                if (ex != null) {
                    ProtocoloExamen pe = new ProtocoloExamen();
                    pe.setProtocolo(saved);
                    pe.setExamen(ex);
                    pe.setObligatorio(item.obligatorio());
                    pe.setUsuarioCreacion(user);
                    saved.getExamenes().add(pe);
                }
            }
        }
        return mapToDto(protocolos.save(saved));
    }

    @Override
    @Transactional
    public ProtocoloResponse actualizar(Integer id, ProtocoloRequest dto, Integer idUsuario) {
        Protocolo p = protocolos.findById(id)
            .orElseThrow(() -> new BusinessException("Protocolo no encontrado", HttpStatus.NOT_FOUND));
        PuestoTrabajo puesto = puestos.findById(dto.idPuesto())
            .orElseThrow(() -> new BusinessException("Puesto no encontrado", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        p.setPuesto(puesto);
        p.setNombre(dto.nombre().trim());
        p.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        p.setUsuarioModificacion(user);

        p.getExamenes().clear();
        protocoloExamenes.deleteByProtocoloId(id);

        if (dto.examenes() != null) {
            for (ProtocoloExamenItem item : dto.examenes()) {
                Examen ex = examenes.findById(item.idExamen()).orElse(null);
                if (ex != null) {
                    ProtocoloExamen pe = new ProtocoloExamen();
                    pe.setProtocolo(p);
                    pe.setExamen(ex);
                    pe.setObligatorio(item.obligatorio());
                    pe.setUsuarioCreacion(user);
                    p.getExamenes().add(pe);
                }
            }
        }
        Protocolo savedProtocolo = protocolos.save(p);

        // Sincronizar automáticamente las evaluaciones PENDIENTES vinculadas a este protocolo
        List<Evaluacion> evals = evaluacionRepository.findByProtocoloId(id);
        for (Evaluacion ev : evals) {
            if ("PENDIENTE".equalsIgnoreCase(ev.getEstado())) {
                ev.getExamenes().clear();
                evaluacionRepository.saveAndFlush(ev);

                for (ProtocoloExamen pe : savedProtocolo.getExamenes()) {
                    EvaluacionExamen ee = new EvaluacionExamen();
                    ee.setEvaluacion(ev);
                    ee.setExamen(pe.getExamen());
                    ee.setObligatorio(pe.isObligatorio());
                    ee.setEstado("PENDIENTE");
                    ee.setUsuarioCreacion(user);
                    ev.getExamenes().add(ee);
                }
                evaluacionRepository.save(ev);
            }
        }

        return mapToDto(savedProtocolo);
    }

    @Override
    @Transactional
    public ProtocoloResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario) {
        Protocolo p = protocolos.findById(id)
            .orElseThrow(() -> new BusinessException("Protocolo no encontrado", HttpStatus.NOT_FOUND));
        p.setEstado(estado);
        usuarios.findById(idUsuario).ifPresent(p::setUsuarioModificacion);
        return mapToDto(protocolos.save(p));
    }

    private ProtocoloResponse mapToDto(Protocolo p) {
        List<ProtocoloExamenDetail> details = new ArrayList<>();
        if (p.getExamenes() != null) {
            for (ProtocoloExamen pe : p.getExamenes()) {
                details.add(new ProtocoloExamenDetail(pe.getExamen().getId(), pe.getExamen().getNombre(), pe.isObligatorio()));
            }
        }
        return new ProtocoloResponse(
            p.getId(),
            p.getPuesto().getId(),
            p.getPuesto().getNombre(),
            p.getPuesto().getEmpresa().getRazonSocial(),
            p.getNombre(),
            p.getDescripcion(),
            p.isEstado(),
            details
        );
    }
}
