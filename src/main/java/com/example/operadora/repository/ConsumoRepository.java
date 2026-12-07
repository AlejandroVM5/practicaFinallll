package com.example.operadora.repository;

import com.example.operadora.entity.Consumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsumoRepository extends JpaRepository<Consumo, Integer> {
    List<Consumo> findByMesAndAnio(Integer mes, Integer anio);
}
