package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Empresa;
import com.saluslaboris.api.entity.PuestoTrabajo;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.EmpresaRepository;
import com.saluslaboris.api.repository.PuestoTrabajoRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.PuestoTrabajoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PuestoTrabajoServiceImpl implements PuestoTrabajoService {
    private final PuestoTrabajoRepository puestos;
    private final EmpresaRepository empresas;
    private final UsuarioRepository usuarios;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PuestoResponse> listar(int page, int size) {
        Page<PuestoTrabajo> p = puestos.findAllByOrderByNombreAsc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PuestoResponse> listarPorEmpresa(Integer idEmpresa) {
        return puestos.findByEmpresaIdAndEstadoTrue(idEmpresa).stream().map(this::mapToDto).toList();
    }

    @Override
    @Transactional
    public PuestoResponse crear(PuestoRequest dto, Integer idUsuario) {
        Empresa empresa = empresas.findById(dto.idEmpresa())
            .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        PuestoTrabajo p = new PuestoTrabajo();
        p.setEmpresa(empresa);
        p.setNombre(dto.nombre().trim());
        p.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        p.setUsuarioCreacion(user);
        return mapToDto(puestos.save(p));
    }

    @Override
    @Transactional
    public PuestoResponse actualizar(Integer id, PuestoRequest dto, Integer idUsuario) {
        PuestoTrabajo p = puestos.findById(id)
            .orElseThrow(() -> new BusinessException("Puesto no encontrado", HttpStatus.NOT_FOUND));
        Empresa empresa = empresas.findById(dto.idEmpresa())
            .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        p.setEmpresa(empresa);
        p.setNombre(dto.nombre().trim());
        p.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        p.setUsuarioModificacion(user);
        return mapToDto(puestos.save(p));
    }

    @Override
    @Transactional
    public PuestoResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario) {
        PuestoTrabajo p = puestos.findById(id)
            .orElseThrow(() -> new BusinessException("Puesto no encontrado", HttpStatus.NOT_FOUND));
        p.setEstado(estado);
        usuarios.findById(idUsuario).ifPresent(p::setUsuarioModificacion);
        return mapToDto(puestos.save(p));
    }

    private PuestoResponse mapToDto(PuestoTrabajo p) {
        return new PuestoResponse(
            p.getId(),
            p.getEmpresa().getId(),
            p.getEmpresa().getRazonSocial(),
            p.getNombre(),
            p.getDescripcion(),
            p.isEstado()
        );
    }
}
