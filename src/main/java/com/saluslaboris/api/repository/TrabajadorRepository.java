package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.Trabajador;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Integer> {
    Optional<Trabajador> findByPersonaIdAndEmpresaId(Integer idPersona, Integer idEmpresa);
    List<Trabajador> findByPersonaId(Integer idPersona);
    List<Trabajador> findByEmpresaId(Integer idEmpresa);
    Page<Trabajador> findAllByOrderByFechaCreacionDesc(Pageable pageable);
}
