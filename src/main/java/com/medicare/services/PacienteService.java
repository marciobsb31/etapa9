package com.medicare.services;

import com.medicare.entities.Paciente;
import com.medicare.repositories.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository repository;

    public Paciente salvar(Paciente paciente) {
        // Verifica se CPF já existe
        Optional<Paciente> existente = repository.findByCpf(paciente.getCpf());
        if (existente.isPresent() && !existente.get().getId().equals(paciente.getId())) {
            throw new IllegalArgumentException("Já existe um paciente cadastrado com este CPF.");
        }
        return repository.save(paciente);
    }

    public List<Paciente> listarTodos() {
        return repository.findAll();
    }

    public Optional<Paciente> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Optional<Paciente> buscarPorCpf(String cpf) {
        return repository.findByCpf(cpf);
    }
}
