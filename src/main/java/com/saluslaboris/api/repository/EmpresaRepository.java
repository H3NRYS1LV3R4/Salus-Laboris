package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.Empresa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Integer> {
    Optional<Empresa> findByRuc(String ruc);
    boolean existsByRuc(String ruc);
    Page<Empresa> findAllByOrderByRazonSocialAsc(Pageable pageable);
    java.util.List<Empresa> findByEstadoTrueOrderByRazonSocialAsc();
}
