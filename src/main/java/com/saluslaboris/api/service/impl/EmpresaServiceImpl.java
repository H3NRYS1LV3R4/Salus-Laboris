package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Empresa;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.EmpresaRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.EmpresaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmpresaServiceImpl implements EmpresaService {
    private final EmpresaRepository empresas;
    private final UsuarioRepository usuarios;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmpresaResponse> listar(int page, int size) {
        Page<Empresa> p = empresas.findAllByOrderByRazonSocialAsc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<EmpresaResponse> listarActivas() {
        return empresas.findByEstadoTrueOrderByRazonSocialAsc().stream().map(this::mapToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponse obtener(Integer id) {
        return empresas.findById(id).map(this::mapToDto)
            .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public EmpresaResponse crear(EmpresaRequest dto, Integer idUsuario) {
        if (empresas.existsByRuc(dto.ruc().trim())) {
            throw new BusinessException("El RUC ya se encuentra registrado", HttpStatus.CONFLICT);
        }
        Usuario user = usuarios.findById(idUsuario)
            .orElseThrow(() -> new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        Empresa e = new Empresa();
        e.setRuc(dto.ruc().trim());
        e.setRazonSocial(dto.razonSocial().trim());
        e.setDireccion(dto.direccion() != null ? dto.direccion().trim() : null);
        e.setCorreo(dto.correo() != null ? dto.correo().trim() : null);
        e.setTelefono(dto.telefono() != null ? dto.telefono().trim() : null);
        e.setUsuarioCreacion(user);
        return mapToDto(empresas.save(e));
    }

    @Override
    @Transactional
    public EmpresaResponse actualizar(Integer id, EmpresaRequest dto, Integer idUsuario) {
        Empresa e = empresas.findById(id)
            .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));

        empresas.findByRuc(dto.ruc().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessException("El RUC ya le pertenece a otra empresa", HttpStatus.CONFLICT);
            }
        });

        Usuario user = usuarios.findById(idUsuario).orElse(null);
        e.setRuc(dto.ruc().trim());
        e.setRazonSocial(dto.razonSocial().trim());
        e.setDireccion(dto.direccion() != null ? dto.direccion().trim() : null);
        e.setCorreo(dto.correo() != null ? dto.correo().trim() : null);
        e.setTelefono(dto.telefono() != null ? dto.telefono().trim() : null);
        e.setUsuarioModificacion(user);
        return mapToDto(empresas.save(e));
    }

    @Override
    @Transactional
    public EmpresaResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario) {
        Empresa e = empresas.findById(id)
            .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));
        e.setEstado(estado);
        usuarios.findById(idUsuario).ifPresent(e::setUsuarioModificacion);
        return mapToDto(empresas.save(e));
    }

    private EmpresaResponse mapToDto(Empresa e) {
        return new EmpresaResponse(
            e.getId(),
            e.getRuc(),
            e.getRazonSocial(),
            e.getDireccion(),
            e.getCorreo(),
            e.getTelefono(),
            e.isEstado(),
            e.getFechaCreacion()
        );
    }
}
