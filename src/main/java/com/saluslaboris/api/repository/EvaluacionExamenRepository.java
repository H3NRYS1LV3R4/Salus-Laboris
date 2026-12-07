package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.EvaluacionExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluacionExamenRepository extends JpaRepository<EvaluacionExamen, Integer> {
    List<EvaluacionExamen> findByEvaluacionId(Integer idEvaluacion);
}
