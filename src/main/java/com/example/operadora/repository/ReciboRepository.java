package com.example.operadora.repository;

import com.example.operadora.entity.Recibo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReciboRepository extends JpaRepository<Recibo, Integer> {
    List<Recibo> findByLinea_Cliente_IdClienteAndEstado(Integer idCliente, String estado);
    boolean existsByLinea_Cliente_IdClienteAndEstado(Integer idCliente, String estado);
}
