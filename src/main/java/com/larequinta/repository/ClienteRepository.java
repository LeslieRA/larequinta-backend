package com.larequinta.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.larequinta.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    boolean existsByCorreo(String correo);
    Optional<Cliente> findByCorreo(String correo); 
    List<Cliente> findByEliminadoFalse();
}