package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.Protocolo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProtocoloRepository extends JpaRepository<Protocolo, Integer> {
    List<Protocolo> findByPuestoIdAndEstadoTrue(Integer idPuesto);
    Page<Protocolo> findAllByOrderByNombreAsc(Pageable pageable);
}
