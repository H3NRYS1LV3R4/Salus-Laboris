package com.saluslaboris.api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class OcupacionalDtos {
    private OcupacionalDtos() {}

    // EMPRESA
    public record EmpresaRequest(
        @NotBlank @Pattern(regexp = "^\\d{11}$", message = "El RUC debe tener 11 dígitos") String ruc,
        @NotBlank @Size(max = 200) String razonSocial,
        @Size(max = 250) String direccion,
        @Email @Size(max = 150) String correo,
        @Size(max = 20) String telefono
    ) {}

    public record EmpresaResponse(
        Integer id,
        String ruc,
        String razonSocial,
        String direccion,
        String correo,
        String telefono,
        boolean estado,
        LocalDateTime fechaCreacion
    ) {}

    // PUESTO DE TRABAJO
    public record PuestoRequest(
        @NotNull @Positive Integer idEmpresa,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 250) String descripcion
    ) {}

    public record PuestoResponse(
        Integer id,
        Integer idEmpresa,
        String empresaNombre,
        String nombre,
        String descripcion,
        boolean estado
    ) {}

    // TRABAJADOR
    public record TrabajadorRequest(
        @NotNull @Positive Integer idPersona,
        @NotNull @Positive Integer idEmpresa,
        @NotNull @Positive Integer idPuesto
    ) {}

    public record TrabajadorResponse(
        Integer id,
        Integer idPersona,
        String nombreCompleto,
        String tipoDocumento,
        String nroDocumento,
        Integer idEmpresa,
        String empresaRazonSocial,
        Integer idPuesto,
        String puestoNombre,
        boolean estado,
        LocalDateTime fechaCreacion
    ) {}

    // EXAMEN
    public record ExamenRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 250) String descripcion
    ) {}

    public record ExamenResponse(
        Integer id,
        String nombre,
        String descripcion,
        boolean estado
    ) {}

    // PROTOCOLO
    public record ProtocoloExamenItem(
        @NotNull @Positive Integer idExamen,
        boolean obligatorio
    ) {}

    public record ProtocoloRequest(
        @NotNull @Positive Integer idPuesto,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 250) String descripcion,
        List<ProtocoloExamenItem> examenes
    ) {}

    public record ProtocoloExamenDetail(
        Integer idExamen,
        String examenNombre,
        boolean obligatorio
    ) {}

    public record ProtocoloResponse(
        Integer id,
        Integer idPuesto,
        String puestoNombre,
        String empresaNombre,
        String nombre,
        String descripcion,
        boolean estado,
        List<ProtocoloExamenDetail> examenes
    ) {}

    // EVALUACION
    public record EvaluacionCreateRequest(
        @NotNull @Positive Integer idTrabajador,
        @NotNull @Positive Integer idProtocolo,
        @NotNull LocalDate fechaEvaluacion,
        String observacion
    ) {}

    public record ExamenResultadoUpdate(
        @NotNull @Positive Integer idEvaluacionExamen,
        @NotBlank String estado, // COMPLETADO, OBSERVADO
        String observacion
    ) {}

    public record ValidarEvaluacionRequest(
        @NotBlank String estadoFinal, // FINALIZADO, OBSERVADO
        String observacion
    ) {}

    public record EvaluacionExamenResponse(
        Integer id,
        Integer idExamen,
        String examenNombre,
        boolean obligatorio,
        String estado,
        String observacion,
        LocalDateTime fechaResultado
    ) {}

    public record EvaluacionResponse(
        Integer id,
        Integer idTrabajador,
        String trabajadorNombre,
        String trabajadorDocumento,
        String empresaRazonSocial,
        String puestoNombre,
        Integer idProtocolo,
        String protocoloNombre,
        LocalDate fechaEvaluacion,
        String estado,
        String observacion,
        String validadorNombre,
        LocalDateTime fechaValidacion,
        List<EvaluacionExamenResponse> examenes
    ) {}

    // CERTIFICADO
    public record EmitirCertificadoRequest(
        @NotNull @Positive Integer idEvaluacion,
        @NotBlank String resultadoAptitud, // APTO, APTO_CON_RESTRICCIONES, NO_APTO
        String conclusiones,
        String recomendaciones,
        String restricciones,
        LocalDate fechaVigenciaFin
    ) {}

    public record CertificadoResponse(
        Integer id,
        Integer idEvaluacion,
        String codigo,
        String trabajadorNombre,
        String trabajadorDocumento,
        String empresaRazonSocial,
        String puestoNombre,
        LocalDate fechaEvaluacion,
        String resultadoAptitud,
        String conclusiones,
        String recomendaciones,
        String restricciones,
        LocalDateTime fechaEmision,
        LocalDate fechaVigenciaFin,
        String medicoFirmante,
        String estado
    ) {}
}
