package com.medicare.services;

import com.medicare.entities.Consulta;
import com.medicare.repositories.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository repository;

    public Consulta agendarConsulta(Consulta consulta) {
        if (consulta.getDataHora().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data da consulta não pode estar no passado.");
        }
        consulta.setStatus("AGENDADO");
        return repository.save(consulta);
    }

    public Consulta atualizarStatus(Long id, String novoStatus) {
        Optional<Consulta> obj = repository.findById(id);
        if (obj.isPresent()) {
            Consulta consulta = obj.get();
            consulta.setStatus(novoStatus);
            return repository.save(consulta);
        }
        throw new IllegalArgumentException("Consulta não encontrada.");
    }

    public List<Consulta> listarTodas() {
        return repository.findAll();
    }

    public List<Consulta> listarPorStatus(String status) {
        return repository.findByStatus(status);
    }
    
    public Optional<Consulta> buscarPorId(Long id) {
        return repository.findById(id);
    }
}
