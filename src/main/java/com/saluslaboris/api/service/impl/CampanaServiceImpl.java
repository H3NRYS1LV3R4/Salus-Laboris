package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.CampanaDtos.*;
import com.saluslaboris.api.entity.*;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.*;
import com.saluslaboris.api.service.CampanaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CampanaServiceImpl implements CampanaService {

    private final EmpresaRepository empresaRepository;
    private final PersonaRepository personaRepository;
    private final PuestoTrabajoRepository puestoTrabajoRepository;
    private final ProtocoloRepository protocoloRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final CertificadoRepository certificadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProtocoloExamenRepository protocoloExamenRepository;
    private final ExamenRepository examenRepository;

    @Override
    @Transactional
    public List<TurnoResponse> cargarNomina(CargarNominaRequest dto, Integer idUsuario) {
        Empresa empresa = empresaRepository.findById(dto.empresaId())
                .orElseThrow(() -> new BusinessException("Empresa no encontrada", HttpStatus.NOT_FOUND));

        Usuario user = idUsuario != null
                ? usuarioRepository.findById(idUsuario).orElse(null)
                : usuarioRepository.findAll().stream().findFirst().orElse(null);

        for (FilaTrabajadorDto fila : dto.trabajadores()) {
            if (fila.dni() == null || fila.dni().isBlank()) continue;

            String dni = fila.dni().trim();
            String nombres = (fila.nombres() != null && !fila.nombres().isBlank()) ? fila.nombres().trim() : "Colaborador";
            String apellidos = (fila.apellidos() != null && !fila.apellidos().isBlank()) ? fila.apellidos().trim() : "Sin Apellido";
            String cargo = (fila.cargo() != null && !fila.cargo().isBlank()) ? fila.cargo().trim() : "Operario General";
            String tipoEval = (fila.tipoEvaluacion() != null && !fila.tipoEvaluacion().isBlank()) ? fila.tipoEvaluacion().trim() : "Periódica Anual";
            String tel = (fila.telefono() != null && !fila.telefono().isBlank()) ? fila.telefono().trim() : null;
            String cor = (fila.correo() != null && !fila.correo().isBlank()) ? fila.correo().trim() : null;

            // 1. Persona
            Persona persona = personaRepository.findByNroDocumento(dni).orElse(null);
            if (persona == null) {
                persona = new Persona();
                persona.setTipoDocumento("DNI");
                persona.setNroDocumento(dni);
                persona.setNombres(nombres);
                String[] parts = apellidos.split("\\s+", 2);
                persona.setApellidoPaterno(parts[0]);
                persona.setApellidoMaterno(parts.length > 1 ? parts[1] : null);
                persona.setFechaNacimiento(LocalDate.of(1990, 1, 1));
                persona.setTelefono(tel);
                persona.setCorreo(cor);
                persona.setEstado(true);
                persona = personaRepository.save(persona);
            } else {
                if (tel != null) persona.setTelefono(tel);
                if (cor != null) persona.setCorreo(cor);
                persona = personaRepository.save(persona);
            }

            // 2. Puesto de trabajo para la empresa
            PuestoTrabajo puesto = puestoTrabajoRepository
                    .findFirstByEmpresaIdAndNombreIgnoreCase(empresa.getId(), cargo)
                    .orElse(null);
            if (puesto == null) {
                puesto = new PuestoTrabajo();
                puesto.setEmpresa(empresa);
                puesto.setNombre(cargo);
                puesto.setDescripcion("Puesto registrado automáticamente por nómina de campaña");
                puesto.setEstado(true);
                puesto.setUsuarioCreacion(user);
                puesto = puestoTrabajoRepository.save(puesto);
            }

            // 3. Protocolo para el puesto
            List<Protocolo> protocolos = protocoloRepository.findByPuestoIdAndEstadoTrue(puesto.getId());
            Protocolo protocolo;
            if (protocolos.isEmpty()) {
                protocolo = new Protocolo();
                protocolo.setPuesto(puesto);
                protocolo.setNombre("Protocolo " + tipoEval + " - " + puesto.getNombre());
                protocolo.setDescripcion("Protocolo ocupacional generado para campaña");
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

            // 4. Trabajador
            Optional<Trabajador> trabOpt = trabajadorRepository.findByPersonaIdAndEmpresaId(persona.getId(), empresa.getId());
            Trabajador trabajador;
            if (trabOpt.isPresent()) {
                trabajador = trabOpt.get();
                if (!trabajador.getPuesto().getId().equals(puesto.getId())) {
                    trabajador.setPuesto(puesto);
                    trabajador = trabajadorRepository.save(trabajador);
                }
            } else {
                trabajador = new Trabajador();
                trabajador.setPersona(persona);
                trabajador.setEmpresa(empresa);
                trabajador.setPuesto(puesto);
                trabajador.setEstado(true);
                trabajador.setUsuarioCreacion(user);
                trabajador = trabajadorRepository.save(trabajador);
            }

            // 5. Evaluación ocupacional
            List<Evaluacion> evals = evaluacionRepository.findByTrabajadorId(trabajador.getId());
            Evaluacion evaluacion = evals.stream()
                    .filter(e -> "PENDIENTE".equalsIgnoreCase(e.getEstado()) || "EN_PROCESO".equalsIgnoreCase(e.getEstado()))
                    .findFirst()
                    .orElse(null);

            if (evaluacion == null) {
                evaluacion = new Evaluacion();
                evaluacion.setTrabajador(trabajador);
                evaluacion.setProtocolo(protocolo);
                evaluacion.setFechaEvaluacion(LocalDate.now());
                evaluacion.setEstado("PENDIENTE");
                evaluacion.setObservacion(tipoEval);
                evaluacion.setUsuarioCreacion(user);
                evaluacion = evaluacionRepository.save(evaluacion);

                // Copiar exámenes del protocolo a la evaluación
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
                evaluacion = evaluacionRepository.save(evaluacion);
            }
        }

        return obtenerPorEmpresa(dto.empresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoResponse> obtenerPorEmpresa(Integer empresaId) {
        List<Trabajador> lista = trabajadorRepository.findByEmpresaId(empresaId);
        lista.sort(Comparator.comparing(Trabajador::getId));

        List<TurnoResponse> result = new ArrayList<>();
        int turnoNum = 1;

        for (Trabajador t : lista) {
            Persona p = t.getPersona();
            PuestoTrabajo puesto = t.getPuesto();

            List<Evaluacion> evals = evaluacionRepository.findByTrabajadorId(t.getId());
            evals.sort((a, b) -> b.getId().compareTo(a.getId()));

            Evaluacion ev = !evals.isEmpty() ? evals.get(0) : null;
            Certificado cert = ev != null ? certificadoRepository.findByEvaluacionId(ev.getId()).orElse(null) : null;

            String estadoCircuito;
            String resultadoAptitud = null;
            String certificadoCodigo = null;
            String observaciones = null;

            if (cert != null) {
                estadoCircuito = "COMPLETO";
                certificadoCodigo = cert.getCodigo();
                resultadoAptitud = cert.getResultadoAptitud();
                observaciones = cert.getConclusiones();
            } else if (ev != null) {
                if ("FINALIZADO".equalsIgnoreCase(ev.getEstado()) || "FINALIZADA".equalsIgnoreCase(ev.getEstado())) {
                    estadoCircuito = "COMPLETO";
                    resultadoAptitud = "APTO";
                } else if ("EN_PROCESO".equalsIgnoreCase(ev.getEstado()) || "OBSERVADO".equalsIgnoreCase(ev.getEstado()) || "OBSERVADA".equalsIgnoreCase(ev.getEstado())) {
                    estadoCircuito = "EN_EVALUACION";
                } else {
                    estadoCircuito = "EN_ESPERA";
                }
                observaciones = ev.getObservacion();
            } else {
                estadoCircuito = "EN_ESPERA";
            }

            String apellidos = (p.getApellidoPaterno() + (p.getApellidoMaterno() != null ? " " + p.getApellidoMaterno() : "")).trim();
            String tipoEval = ev != null && ev.getObservacion() != null && !ev.getObservacion().isBlank()
                    ? ev.getObservacion()
                    : "Periódica Anual";
            String fechaAtencion = ev != null ? ev.getFechaEvaluacion().toString() : LocalDate.now().toString();

            result.add(new TurnoResponse(
                    turnoNum++,
                    p.getNroDocumento(),
                    p.getNombres(),
                    apellidos,
                    puesto.getNombre(),
                    tipoEval,
                    p.getTelefono(),
                    p.getCorreo(),
                    estadoCircuito,
                    t.getId(),
                    ev != null ? ev.getId() : null,
                    certificadoCodigo,
                    resultadoAptitud,
                    fechaAtencion,
                    observaciones
            ));
        }

        return result;
    }

    @Override
    @Transactional
    public TurnoResponse atenderTurno(Integer evaluacionId, AtenderTurnoRequest dto, Integer idUsuario) {
        Evaluacion ev = evaluacionRepository.findById(evaluacionId)
                .orElseThrow(() -> new BusinessException("Evaluación no encontrada", HttpStatus.NOT_FOUND));

        ev.setEstado("EN_PROCESO");
        if (dto.observaciones() != null && !dto.observaciones().isBlank()) {
            ev.setObservacion(dto.observaciones().trim());
        }
        if (idUsuario != null) {
            usuarioRepository.findById(idUsuario).ifPresent(ev::setUsuarioModificacion);
        }
        evaluacionRepository.save(ev);

        return mapToTurnoResponse(ev, 1);
    }

    @Override
    @Transactional
    public TurnoResponse dictaminarTurno(Integer evaluacionId, DictaminarTurnoRequest dto, Integer idUsuario) {
        Evaluacion ev = evaluacionRepository.findById(evaluacionId)
                .orElseThrow(() -> new BusinessException("Evaluación no encontrada", HttpStatus.NOT_FOUND));

        Usuario medico = (idUsuario != null)
                ? usuarioRepository.findById(idUsuario).orElse(null)
                : null;
        if (medico == null) {
            medico = usuarioRepository.findAll().stream().findFirst().orElse(null);
        }

        Certificado cert = certificadoRepository.findByEvaluacionId(evaluacionId).orElse(null);
        if (cert == null) {
            int year = LocalDate.now().getYear();
            long total = certificadoRepository.count() + 1;
            String codigo = String.format("CERT-%d-%04d", year, total);
            while (certificadoRepository.findByCodigo(codigo).isPresent()) {
                total++;
                codigo = String.format("CERT-%d-%04d", year, total);
            }

            cert = new Certificado();
            cert.setEvaluacion(ev);
            cert.setCodigo(codigo);
            cert.setResultadoAptitud(dto.resultadoAptitud().trim().toUpperCase());
            cert.setConclusiones(dto.conclusiones() != null ? dto.conclusiones().trim() : null);
            cert.setRecomendaciones(dto.recomendaciones() != null ? dto.recomendaciones().trim() : null);
            cert.setRestricciones(dto.restricciones() != null ? dto.restricciones().trim() : null);
            cert.setFechaEmision(LocalDateTime.now().withNano(0));
            LocalDate vigencia = (dto.fechaVigenciaFin() != null && !dto.fechaVigenciaFin().isBlank())
                    ? LocalDate.parse(dto.fechaVigenciaFin())
                    : LocalDate.now().plusYears(1);
            cert.setFechaVigenciaFin(vigencia);
            cert.setMedicoFirmante(medico);
            cert.setEstado("EMITIDO");
        } else {
            cert.setResultadoAptitud(dto.resultadoAptitud().trim().toUpperCase());
            cert.setConclusiones(dto.conclusiones() != null ? dto.conclusiones().trim() : null);
            cert.setRecomendaciones(dto.recomendaciones() != null ? dto.recomendaciones().trim() : null);
            cert.setRestricciones(dto.restricciones() != null ? dto.restricciones().trim() : null);
        }
        certificadoRepository.save(cert);

        ev.setEstado("FINALIZADO");
        ev.setUsuarioValidador(medico);
        ev.setFechaValidacion(LocalDateTime.now().withNano(0));
        evaluacionRepository.save(ev);

        return mapToTurnoResponse(ev, 1);
    }

    private TurnoResponse mapToTurnoResponse(Evaluacion ev, int turnoNum) {
        Trabajador t = ev.getTrabajador();
        Persona p = t.getPersona();
        PuestoTrabajo puesto = t.getPuesto();
        Certificado cert = certificadoRepository.findByEvaluacionId(ev.getId()).orElse(null);

        String estadoCircuito = cert != null || "FINALIZADO".equalsIgnoreCase(ev.getEstado())
                ? "COMPLETO"
                : ("EN_PROCESO".equalsIgnoreCase(ev.getEstado()) || "OBSERVADO".equalsIgnoreCase(ev.getEstado())
                    ? "EN_EVALUACION"
                    : "EN_ESPERA");

        String apellidos = (p.getApellidoPaterno() + (p.getApellidoMaterno() != null ? " " + p.getApellidoMaterno() : "")).trim();
        return new TurnoResponse(
                turnoNum,
                p.getNroDocumento(),
                p.getNombres(),
                apellidos,
                puesto.getNombre(),
                ev.getObservacion() != null ? ev.getObservacion() : "Periódica Anual",
                p.getTelefono(),
                p.getCorreo(),
                estadoCircuito,
                t.getId(),
                ev.getId(),
                cert != null ? cert.getCodigo() : null,
                cert != null ? cert.getResultadoAptitud() : null,
                ev.getFechaEvaluacion().toString(),
                cert != null ? cert.getConclusiones() : ev.getObservacion()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ConsultaTrabajadorResponse consultarEstadoTrabajador(ConsultaTrabajadorRequest dto) {
        if (dto.dni() == null || dto.dni().isBlank()) {
            throw new BusinessException("El número de documento (DNI) es obligatorio.", HttpStatus.BAD_REQUEST);
        }
        if (dto.fechaNacimiento() == null || dto.fechaNacimiento().isBlank()) {
            throw new BusinessException("La fecha de nacimiento es obligatoria (formato DD-MM-YYYY).", HttpStatus.BAD_REQUEST);
        }

        LocalDate parsedDate = parseDate(dto.fechaNacimiento());
        if (parsedDate == null) {
            throw new BusinessException("Formato de fecha inválido. Utilice el formato DD-MM-YYYY (ej. 01-01-1990).", HttpStatus.BAD_REQUEST);
        }

        Persona persona = personaRepository.findByNroDocumento(dto.dni().trim())
                .orElseThrow(() -> new BusinessException("No se encontró ningún trabajador registrado con el DNI " + dto.dni(), HttpStatus.NOT_FOUND));

        if (!persona.getFechaNacimiento().equals(parsedDate)) {
            throw new BusinessException("La fecha de nacimiento no coincide con los registros del colaborador.", HttpStatus.UNAUTHORIZED);
        }

        List<Trabajador> trabajadores = trabajadorRepository.findByPersonaId(persona.getId());
        if (trabajadores.isEmpty()) {
            throw new BusinessException("El colaborador no registra asignación a ninguna empresa o campaña ocupacional.", HttpStatus.NOT_FOUND);
        }

        trabajadores.sort((a, b) -> b.getId().compareTo(a.getId()));
        Trabajador trabajador = trabajadores.get(0);
        Empresa empresa = trabajador.getEmpresa();
        PuestoTrabajo puesto = trabajador.getPuesto();

        List<Evaluacion> evals = evaluacionRepository.findByTrabajadorId(trabajador.getId());
        evals.sort((a, b) -> b.getId().compareTo(a.getId()));

        Evaluacion ev = !evals.isEmpty() ? evals.get(0) : null;
        Certificado cert = ev != null ? certificadoRepository.findByEvaluacionId(ev.getId()).orElse(null) : null;

        String estadoCircuito;
        String resultadoAptitud = "PENDIENTE";
        String certificadoCodigo = null;
        String fechaEmision = null;
        String vigenciaHasta = null;
        String medicoFirmante = null;
        String conclusiones = null;
        String recomendaciones = null;
        String restricciones = null;
        String observaciones = ev != null ? ev.getObservacion() : null;

        if (cert != null) {
            estadoCircuito = "COMPLETO";
            certificadoCodigo = cert.getCodigo();
            resultadoAptitud = cert.getResultadoAptitud();
            fechaEmision = cert.getFechaEmision() != null ? cert.getFechaEmision().toLocalDate().toString() : null;
            vigenciaHasta = cert.getFechaVigenciaFin() != null ? cert.getFechaVigenciaFin().toString() : null;
            if (cert.getMedicoFirmante() != null && cert.getMedicoFirmante().getPersona() != null) {
                medicoFirmante = cert.getMedicoFirmante().getPersona().getNombres() + " " + cert.getMedicoFirmante().getPersona().getApellidoPaterno();
            }
            conclusiones = cert.getConclusiones();
            recomendaciones = cert.getRecomendaciones();
            restricciones = cert.getRestricciones();
        } else if (ev != null) {
            if ("FINALIZADO".equalsIgnoreCase(ev.getEstado())) {
                estadoCircuito = "COMPLETO";
                resultadoAptitud = "APTO";
            } else if ("EN_PROCESO".equalsIgnoreCase(ev.getEstado()) || "OBSERVADO".equalsIgnoreCase(ev.getEstado())) {
                estadoCircuito = "EN_EVALUACION";
            } else {
                estadoCircuito = "EN_ESPERA";
            }
        } else {
            estadoCircuito = "EN_ESPERA";
        }

        String apellidos = (persona.getApellidoPaterno() + (persona.getApellidoMaterno() != null ? " " + persona.getApellidoMaterno() : "")).trim();
        String tipoEval = ev != null && ev.getObservacion() != null && !ev.getObservacion().isBlank()
                ? ev.getObservacion()
                : "Periódica Anual";

        return new ConsultaTrabajadorResponse(
                persona.getNroDocumento(),
                persona.getNombres(),
                apellidos,
                persona.getTipoDocumento(),
                empresa != null ? empresa.getRazonSocial() : "Empresa Asignada",
                empresa != null ? empresa.getRuc() : "Sin RUC",
                puesto != null ? puesto.getNombre() : "Puesto de Trabajo",
                tipoEval,
                ev != null ? ev.getFechaEvaluacion().toString() : LocalDate.now().toString(),
                estadoCircuito,
                resultadoAptitud,
                certificadoCodigo,
                fechaEmision,
                vigenciaHasta,
                medicoFirmante,
                conclusiones,
                recomendaciones,
                restricciones,
                observaciones,
                1
        );
    }

    private LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) return null;
        text = text.trim();
        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("d-M-yyyy"),
                DateTimeFormatter.ofPattern("d/M/yyyy")
        );
        for (DateTimeFormatter dtf : formatters) {
            try {
                return LocalDate.parse(text, dtf);
            } catch (DateTimeParseException ignored) {}
        }
        return null;
    }
}
