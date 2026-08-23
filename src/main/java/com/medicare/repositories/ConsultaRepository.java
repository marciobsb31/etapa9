package com.medicare.repositories;

import com.medicare.entities.Consulta;
import com.medicare.entities.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByStatus(String status);
    List<Consulta> findByStatusIn(List<String> statuses);
    List<Consulta> findByMedico(Medico medico);

    @Query("SELECT c FROM Consulta c WHERE c.dataHora >= :start AND c.dataHora < :end ORDER BY c.dataHora ASC")
    List<Consulta> findByDataHoraBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT c FROM Consulta c WHERE c.dataHora >= :start AND c.dataHora < :end AND c.status IN :statuses ORDER BY c.dataHora ASC")
    List<Consulta> findByDataHoraBetweenAndStatusIn(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("statuses") List<String> statuses);

    default List<Consulta> findByData(LocalDate data) {
        return findByDataHoraBetween(data.atStartOfDay(), data.plusDays(1).atStartOfDay());
    }

    default List<Consulta> findByDataAndStatusIn(LocalDate data, List<String> statuses) {
        return findByDataHoraBetweenAndStatusIn(data.atStartOfDay(), data.plusDays(1).atStartOfDay(), statuses);
    }
}
