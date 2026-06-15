package com.bank.cliente.repository;

import com.bank.cliente.domain.Cliente;
import com.bank.cliente.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByIdentificacion(String identificacion);

    boolean existsByIdentificacion(String identificacion);

    List<Cliente> findByEstado(Estado estado);

    List<Cliente> findByNombreContainingIgnoreCase(String nombre);
}
