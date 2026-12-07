package com.example.operadora.repository;

import com.example.operadora.entity.LineaServicio;
import com.example.operadora.entity.LineaServicioId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineaServicioRepository extends JpaRepository<LineaServicio, LineaServicioId> {
    List<LineaServicio> findByLinea_IdLinea(Integer idLinea);
}
