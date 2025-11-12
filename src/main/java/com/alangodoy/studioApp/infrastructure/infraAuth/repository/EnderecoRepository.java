package com.alangodoy.studioApp.infrastructure.infraAuth.repository;


import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnderecoRepository extends JpaRepository <Endereco, Long> {
}
