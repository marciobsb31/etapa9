package com.medicare.repositories;

import com.medicare.entities.Prontuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProntuarioRepository extends JpaRepository<Prontuario, Long> {
    List<Prontuario> findByConsultaMedico(com.medicare.entities.Medico medico);
    java.util.Optional<Prontuario> findByConsulta(com.medicare.entities.Consulta consulta);
}
