package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.PuestoTrabajo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PuestoTrabajoRepository extends JpaRepository<PuestoTrabajo, Integer> {
    List<PuestoTrabajo> findByEmpresaIdAndEstadoTrue(Integer idEmpresa);
    Optional<PuestoTrabajo> findFirstByEmpresaIdAndNombreIgnoreCase(Integer idEmpresa, String nombre);
    Page<PuestoTrabajo> findAllByOrderByNombreAsc(Pageable pageable);
}
