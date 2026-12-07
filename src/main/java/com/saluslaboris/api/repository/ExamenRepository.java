package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.Examen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamenRepository extends JpaRepository<Examen, Integer> {
    Optional<Examen> findByNombre(String nombre);
    List<Examen> findByEstadoTrueOrderByNombreAsc();
    Page<Examen> findAllByOrderByNombreAsc(Pageable pageable);
}
