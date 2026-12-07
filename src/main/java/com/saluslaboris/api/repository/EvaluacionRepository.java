package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.Evaluacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Integer> {
    List<Evaluacion> findByTrabajadorId(Integer idTrabajador);
    List<Evaluacion> findByTrabajadorEmpresaIdOrderByIdDesc(Integer idEmpresa);
    List<Evaluacion> findByProtocoloId(Integer idProtocolo);
    Page<Evaluacion> findAllByOrderByFechaEvaluacionDesc(Pageable pageable);
    Page<Evaluacion> findAllByOrderByIdDesc(Pageable pageable);
}
