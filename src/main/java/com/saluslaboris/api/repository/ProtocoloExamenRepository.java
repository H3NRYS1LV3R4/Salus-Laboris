package com.saluslaboris.api.repository;

import com.saluslaboris.api.entity.ProtocoloExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProtocoloExamenRepository extends JpaRepository<ProtocoloExamen, Integer> {
    List<ProtocoloExamen> findByProtocoloId(Integer idProtocolo);
    void deleteByProtocoloId(Integer idProtocolo);
}
