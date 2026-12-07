package com.example.operadora.repository;

import com.example.operadora.entity.SolicitudCambioPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SolicitudCambioPlanRepository extends JpaRepository<SolicitudCambioPlan, Integer> {
    boolean existsByLinea_IdLineaAndEstado(Integer idLinea, String estado);
}
