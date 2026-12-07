package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.Certificado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CertificadoRepository extends JpaRepository<Certificado, Integer> {
    Optional<Certificado> findByCodigo(String codigo);
    Optional<Certificado> findByEvaluacionId(Integer idEvaluacion);
    Page<Certificado> findAllByOrderByFechaEmisionDesc(Pageable pageable);
}
