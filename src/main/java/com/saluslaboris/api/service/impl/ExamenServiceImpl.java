package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Examen;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.ExamenRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.ExamenService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamenServiceImpl implements ExamenService {
    private final ExamenRepository examenes;
    private final UsuarioRepository usuarios;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ExamenResponse> listar(int page, int size) {
        Page<Examen> p = examenes.findAllByOrderByNombreAsc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamenResponse> listarActivos() {
        return examenes.findByEstadoTrueOrderByNombreAsc().stream().map(this::mapToDto).toList();
    }

    @Override
    @Transactional
    public ExamenResponse crear(ExamenRequest dto, Integer idUsuario) {
        examenes.findByNombre(dto.nombre().trim()).ifPresent(e -> {
            throw new BusinessException("El examen ya existe en el catálogo", HttpStatus.CONFLICT);
        });
        Usuario user = usuarios.findById(idUsuario).orElse(null);
        Examen e = new Examen();
        e.setNombre(dto.nombre().trim());
        e.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        e.setUsuarioCreacion(user);
        return mapToDto(examenes.save(e));
    }

    @Override
    @Transactional
    public ExamenResponse actualizar(Integer id, ExamenRequest dto, Integer idUsuario) {
        Examen e = examenes.findById(id)
            .orElseThrow(() -> new BusinessException("Examen no encontrado", HttpStatus.NOT_FOUND));
        examenes.findByNombre(dto.nombre().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessException("El nombre del examen ya está en uso", HttpStatus.CONFLICT);
            }
        });
        Usuario user = usuarios.findById(idUsuario).orElse(null);
        e.setNombre(dto.nombre().trim());
        e.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        e.setUsuarioModificacion(user);
        return mapToDto(examenes.save(e));
    }

    @Override
    @Transactional
    public ExamenResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario) {
        Examen e = examenes.findById(id)
            .orElseThrow(() -> new BusinessException("Examen no encontrado", HttpStatus.NOT_FOUND));
        e.setEstado(estado);
        usuarios.findById(idUsuario).ifPresent(e::setUsuarioModificacion);
        return mapToDto(examenes.save(e));
    }

    private ExamenResponse mapToDto(Examen e) {
        return new ExamenResponse(e.getId(), e.getNombre(), e.getDescripcion(), e.isEstado());
    }
}
