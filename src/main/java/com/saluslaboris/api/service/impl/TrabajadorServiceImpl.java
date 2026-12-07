package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.*;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Empresa;
import com.saluslaboris.api.entity.Persona;
import com.saluslaboris.api.entity.PuestoTrabajo;
import com.saluslaboris.api.entity.Trabajador;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.EmpresaRepository;
import com.saluslaboris.api.repository.PersonaRepository;
import com.saluslaboris.api.repository.PuestoTrabajoRepository;
import com.saluslaboris.api.repository.TrabajadorRepository;
import com.saluslaboris.api.entity.Evaluacion;
import com.saluslaboris.api.entity.EvaluacionExamen;
import com.saluslaboris.api.entity.Protocolo;
import com.saluslaboris.api.entity.ProtocoloExamen;
import com.saluslaboris.api.repository.EvaluacionExamenRepository;
import com.saluslaboris.api.repository.EvaluacionRepository;
import com.saluslaboris.api.repository.ExamenRepository;
import com.saluslaboris.api.repository.ProtocoloExamenRepository;
import com.saluslaboris.api.repository.ProtocoloRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.TrabajadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrabajadorServiceImpl implements TrabajadorService {
    private final TrabajadorRepository trabajadores;
    private final PersonaRepository personas;
    private final EmpresaRepository empresas;
    private final PuestoTrabajoRepository puestos;
    private final UsuarioRepository usuarios;
    private final ProtocoloRepository protocoloRepository;
    private final ProtocoloExamenRepository protocoloExamenRepository;
    private final ExamenRepository examenRepository;
    private final EvaluacionRepository evaluacionRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TrabajadorResponse> listar(int page, int size) {
        Page<Trabajador> p = trabajadores.findAllByOrderByFechaCreacionDesc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrabajadorResponse> listarPorEmpresa(Integer idEmpresa) {
        return trabajadores.findByEmpresaId(idEmpresa).stream().map(this::mapToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TrabajadorResponse obtener(Integer id) {
        return trabajadores.findById(id).map(this::mapToDto)
            .orElseThrow(() -> new BusinessException("Trabajador no encontrado", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public TrabajadorResponse crear(TrabajadorRequest dto, Integer idUsuario) {
        Persona persona = personas.findById(dto.idPersona())
            .orElseThrow(() -> new BusinessException("Persona no encontrada", HttpStatus.NOT_FOUND));
        Empresa empresa = empresas.findById(dto.idEmpresa())
            .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));
        PuestoTrabajo puesto = puestos.findById(dto.idPuesto())
            .orElseThrow(() -> new BusinessException("Puesto de trabajo no encontrado", HttpStatus.NOT_FOUND));

        trabajadores.findByPersonaIdAndEmpresaId(dto.idPersona(), dto.idEmpresa()).ifPresent(t -> {
            throw new BusinessException("La persona ya se encuentra vinculada a esta empresa", HttpStatus.CONFLICT);
        });

        Usuario user = usuarios.findById(idUsuario).orElse(null);
        Trabajador t = new Trabajador();
        t.setPersona(persona);
        t.setEmpresa(empresa);
        t.setPuesto(puesto);
        t.setUsuarioCreacion(user);
        Trabajador saved = trabajadores.save(t);

        // Garantizar que el puesto tenga un protocolo médico ocupacional
        List<Protocolo> protocolos = protocoloRepository.findByPuestoIdAndEstadoTrue(puesto.getId());
        Protocolo protocolo;
        if (protocolos.isEmpty()) {
            protocolo = new Protocolo();
            protocolo.setPuesto(puesto);
            protocolo.setNombre("Protocolo Ocupacional - " + puesto.getNombre());
            protocolo.setDescripcion("Protocolo generado automáticamente al vincular trabajador");
            protocolo.setEstado(true);
            protocolo.setUsuarioCreacion(user);
            protocolo = protocoloRepository.save(protocolo);

            List<Integer> defaultExamIds = List.of(1, 2, 3, 6, 8);
            for (Integer idEx : defaultExamIds) {
                final Protocolo pFinal = protocolo;
                examenRepository.findById(idEx).ifPresent(ex -> {
                    ProtocoloExamen pe = new ProtocoloExamen();
                    pe.setProtocolo(pFinal);
                    pe.setExamen(ex);
                    pe.setObligatorio(true);
                    pe.setFechaCreacion(LocalDateTime.now());
                    pe.setUsuarioCreacion(user);
                    protocoloExamenRepository.save(pe);
                });
            }
        } else {
            protocolo = protocolos.get(0);
        }

        // Crear automáticamente la evaluación médica ocupacional para la bandeja del médico
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setTrabajador(saved);
        evaluacion.setProtocolo(protocolo);
        evaluacion.setFechaEvaluacion(LocalDate.now());
        evaluacion.setEstado("PENDIENTE");
        evaluacion.setObservacion("Evaluación Ocupacional Periódica");
        evaluacion.setUsuarioCreacion(user);
        evaluacion = evaluacionRepository.save(evaluacion);

        List<ProtocoloExamen> examenesProt = protocoloExamenRepository.findByProtocoloId(protocolo.getId());
        for (ProtocoloExamen pe : examenesProt) {
            EvaluacionExamen ee = new EvaluacionExamen();
            ee.setEvaluacion(evaluacion);
            ee.setExamen(pe.getExamen());
            ee.setObligatorio(pe.isObligatorio());
            ee.setEstado("PENDIENTE");
            ee.setUsuarioCreacion(user);
            evaluacion.getExamenes().add(ee);
        }
        evaluacionRepository.save(evaluacion);

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public TrabajadorResponse actualizar(Integer id, TrabajadorRequest dto, Integer idUsuario) {
        Trabajador t = trabajadores.findById(id)
            .orElseThrow(() -> new BusinessException("Trabajador no encontrado", HttpStatus.NOT_FOUND));
        PuestoTrabajo puesto = puestos.findById(dto.idPuesto())
            .orElseThrow(() -> new BusinessException("Puesto de trabajo no encontrado", HttpStatus.NOT_FOUND));
        Usuario user = usuarios.findById(idUsuario).orElse(null);

        t.setPuesto(puesto);
        t.setUsuarioModificacion(user);
        return mapToDto(trabajadores.save(t));
    }

    @Override
    @Transactional
    public TrabajadorResponse cambiarEstado(Integer id, boolean estado, Integer idUsuario) {
        Trabajador t = trabajadores.findById(id)
            .orElseThrow(() -> new BusinessException("Trabajador no encontrado", HttpStatus.NOT_FOUND));
        t.setEstado(estado);
        usuarios.findById(idUsuario).ifPresent(t::setUsuarioModificacion);
        return mapToDto(trabajadores.save(t));
    }

    private TrabajadorResponse mapToDto(Trabajador t) {
        String nombre = t.getPersona().getNombres() + " " + t.getPersona().getApellidoPaterno() +
            (t.getPersona().getApellidoMaterno() != null ? " " + t.getPersona().getApellidoMaterno() : "");
        return new TrabajadorResponse(
            t.getId(),
            t.getPersona().getId(),
            nombre.trim(),
            t.getPersona().getTipoDocumento(),
            t.getPersona().getNroDocumento(),
            t.getEmpresa().getId(),
            t.getEmpresa().getRazonSocial(),
            t.getPuesto().getId(),
            t.getPuesto().getNombre(),
            t.isEstado(),
            t.getFechaCreacion()
        );
    }
}
