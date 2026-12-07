package com.saluslaboris.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CampanaDtos {

    public record FilaTrabajadorDto(
            @NotBlank String dni,
            @NotBlank String nombres,
            @NotBlank String apellidos,
            String cargo,
            String tipoEvaluacion,
            String telefono,
            String correo
    ) {}

    public record CargarNominaRequest(
            @NotNull Integer empresaId,
            @NotEmpty List<FilaTrabajadorDto> trabajadores
    ) {}

    public record TurnoResponse(
            Integer numeroTurno,
            String dni,
            String nombres,
            String apellidos,
            String cargo,
            String tipoEvaluacion,
            String telefono,
            String correo,
            String estadoCircuito,
            Integer idTrabajador,
            Integer idEvaluacion,
            String certificadoCodigo,
            String resultadoAptitud,
            String fechaAtencion,
            String observaciones
    ) {}

    public record AtenderTurnoRequest(
            String observaciones,
            Boolean triaje,
            Boolean audiometria,
            Boolean espirometria,
            Boolean rayosX,
            Boolean laboratorio,
            Boolean medicinaGeneral
    ) {}

    public record DictaminarTurnoRequest(
            @NotBlank String resultadoAptitud,
            @NotBlank String conclusiones,
            String recomendaciones,
            String restricciones,
            String fechaVigenciaFin
    ) {}

    public record ConsultaTrabajadorRequest(
            @NotBlank String dni,
            @NotBlank String fechaNacimiento
    ) {}

    public record ConsultaTrabajadorResponse(
            String dni,
            String nombres,
            String apellidos,
            String tipoDocumento,
            String empresaRazonSocial,
            String empresaRuc,
            String puestoNombre,
            String tipoEvaluacion,
            String fechaEvaluacion,
            String estadoCircuito,
            String resultadoAptitud,
            String certificadoCodigo,
            String fechaEmisionCertificado,
            String vigenciaHasta,
            String medicoFirmante,
            String conclusiones,
            String recomendaciones,
            String restricciones,
            String observaciones,
            Integer numeroTurno
    ) {}
}
