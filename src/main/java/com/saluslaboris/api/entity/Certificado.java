package com.saluslaboris.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "certificado")
public class Certificado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_certificado")
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evaluacion", nullable = false, unique = true)
    private Evaluacion evaluacion;

    @Column(name = "codigo", nullable = false, length = 50, unique = true)
    private String codigo;

    @Column(name = "resultado_aptitud", nullable = false, length = 50)
    private String resultadoAptitud = "APTO"; // APTO, APTO_CON_RESTRICCIONES, NO_APTO

    @Column(name = "conclusiones", length = 500)
    private String conclusiones;

    @Column(name = "recomendaciones", length = 500)
    private String recomendaciones;

    @Column(name = "restricciones", length = 500)
    private String restricciones;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "fecha_vigencia_fin")
    private LocalDate fechaVigenciaFin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medico_firmante", nullable = false)
    private Usuario medicoFirmante;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "EMITIDO";

    @PrePersist
    void prePersist() {
        if (fechaEmision == null) {
            fechaEmision = LocalDateTime.now().withNano(0);
        }
    }
}
