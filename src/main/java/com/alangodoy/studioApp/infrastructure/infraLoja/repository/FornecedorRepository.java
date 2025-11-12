package com.alangodoy.studioApp.infrastructure.infraLoja.repository;

import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {


}
