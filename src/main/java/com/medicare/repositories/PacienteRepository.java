package com.medicare.repositories;

import com.medicare.entities.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByCpf(String cpf);
    List<Paciente> findByNomeContainingIgnoreCase(String nome);
    List<Paciente> findByConvenioIgnoreCase(String convenio);

    @Query("SELECT p FROM Paciente p WHERE " +
           "(:busca IS NULL OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :busca, '%')) OR p.cpf LIKE CONCAT('%', :busca, '%')) " +
           "AND (:convenio IS NULL OR :convenio = '' OR LOWER(p.convenio) = LOWER(:convenio))")
    List<Paciente> buscar(@Param("busca") String busca, @Param("convenio") String convenio);
}
