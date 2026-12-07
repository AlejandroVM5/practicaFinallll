package com.example.operadora.repository;

import com.example.operadora.entity.Linea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LineaRepository extends JpaRepository<Linea, Integer> {
    List<Linea> findByCliente_IdCliente(Integer idCliente);
    Optional<Linea> findByNumero(String numero);
}
