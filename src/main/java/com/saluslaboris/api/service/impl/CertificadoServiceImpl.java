package com.saluslaboris.api.service.impl;

import com.saluslaboris.api.dto.OcupacionalDtos.CertificadoResponse;
import com.saluslaboris.api.dto.OcupacionalDtos.EmitirCertificadoRequest;
import com.saluslaboris.api.dto.PageResponse;
import com.saluslaboris.api.entity.Certificado;
import com.saluslaboris.api.entity.Evaluacion;
import com.saluslaboris.api.entity.Usuario;
import com.saluslaboris.api.exception.BusinessException;
import com.saluslaboris.api.repository.CertificadoRepository;
import com.saluslaboris.api.repository.EvaluacionRepository;
import com.saluslaboris.api.repository.UsuarioRepository;
import com.saluslaboris.api.service.CertificadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CertificadoServiceImpl implements CertificadoService {

    private final CertificadoRepository certificados;
    private final EvaluacionRepository evaluaciones;
    private final UsuarioRepository usuarios;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CertificadoResponse> listar(int page, int size) {
        Page<Certificado> p = certificados.findAllByOrderByFechaEmisionDesc(PageRequest.of(page, size));
        return PageResponse.of(p.map(this::mapToDto));
    }

    @Override
    @Transactional(readOnly = true)
    public CertificadoResponse obtener(Integer id) {
        return certificados.findById(id).map(this::mapToDto)
            .orElseThrow(() -> new BusinessException("Certificado no encontrado", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public CertificadoResponse obtenerPorCodigo(String codigo) {
        return certificados.findByCodigo(codigo).map(this::mapToDto)
            .orElseThrow(() -> new BusinessException("Certificado con código " + codigo + " no encontrado", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public CertificadoResponse emitir(EmitirCertificadoRequest dto, Integer idUsuario) {
        Evaluacion ev = evaluaciones.findById(dto.idEvaluacion())
            .orElseThrow(() -> new BusinessException("Evaluación ocupacional no encontrada", HttpStatus.NOT_FOUND));

        if (certificados.findByEvaluacionId(ev.getId()).isPresent()) {
            throw new BusinessException("Esta evaluación ya cuenta con un certificado de aptitud emitido.", HttpStatus.BAD_REQUEST);
        }

        Usuario medico = usuarios.findById(idUsuario)
            .orElseThrow(() -> new BusinessException("Médico evaluador no encontrado", HttpStatus.NOT_FOUND));

        int year = LocalDate.now().getYear();
        long total = certificados.count() + 1;
        String codigo = String.format("CERT-%d-%04d", year, total);
        while (certificados.findByCodigo(codigo).isPresent()) {
            total++;
            codigo = String.format("CERT-%d-%04d", year, total);
        }

        Certificado cert = new Certificado();
        cert.setEvaluacion(ev);
        cert.setCodigo(codigo);
        cert.setResultadoAptitud(dto.resultadoAptitud().trim().toUpperCase());
        cert.setConclusiones(dto.conclusiones() != null ? dto.conclusiones().trim() : null);
        cert.setRecomendaciones(dto.recomendaciones() != null ? dto.recomendaciones().trim() : null);
        cert.setRestricciones(dto.restricciones() != null ? dto.restricciones().trim() : null);
        cert.setFechaEmision(LocalDateTime.now().withNano(0));
        cert.setFechaVigenciaFin(dto.fechaVigenciaFin() != null ? dto.fechaVigenciaFin() : LocalDate.now().plusYears(1));
        cert.setMedicoFirmante(medico);
        cert.setEstado("EMITIDO");

        // Asegurar que la evaluación se marque como finalizada y validada por este médico si no lo estaba
        ev.setEstado("FINALIZADO");
        ev.setUsuarioValidador(medico);
        ev.setFechaValidacion(LocalDateTime.now().withNano(0));
        evaluaciones.save(ev);

        Certificado saved = certificados.save(cert);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public CertificadoResponse anular(Integer id, String motivo, Integer idUsuario) {
        Certificado cert = certificados.findById(id)
            .orElseThrow(() -> new BusinessException("Certificado no encontrado", HttpStatus.NOT_FOUND));
        cert.setEstado("ANULADO");
        if (motivo != null && !motivo.isBlank()) {
            cert.setConclusiones((cert.getConclusiones() != null ? cert.getConclusiones() + " | " : "") + "ANULADO: " + motivo.trim());
        }
        return mapToDto(certificados.save(cert));
    }

    private CertificadoResponse mapToDto(Certificado c) {
        Evaluacion ev = c.getEvaluacion();
        String trabajadorNombre = ev.getTrabajador().getPersona().getNombres() + " " +
            ev.getTrabajador().getPersona().getApellidoPaterno() + " " +
            (ev.getTrabajador().getPersona().getApellidoMaterno() != null ? ev.getTrabajador().getPersona().getApellidoMaterno() : "");
        String doc = ev.getTrabajador().getPersona().getTipoDocumento() + ": " + ev.getTrabajador().getPersona().getNroDocumento();
        String medico = c.getMedicoFirmante().getPersona().getNombres() + " " +
            c.getMedicoFirmante().getPersona().getApellidoPaterno();

        return new CertificadoResponse(
            c.getId(),
            ev.getId(),
            c.getCodigo(),
            trabajadorNombre.trim(),
            doc,
            ev.getTrabajador().getEmpresa().getRazonSocial(),
            ev.getTrabajador().getPuesto().getNombre(),
            ev.getFechaEvaluacion(),
            c.getResultadoAptitud(),
            c.getConclusiones(),
            c.getRecomendaciones(),
            c.getRestricciones(),
            c.getFechaEmision(),
            c.getFechaVigenciaFin(),
            medico.trim(),
            c.getEstado()
        );
    }
}
