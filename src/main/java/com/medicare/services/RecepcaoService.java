package com.medicare.services;

import com.medicare.entities.Consulta;
import com.medicare.entities.Medico;
import com.medicare.entities.Paciente;
import com.medicare.repositories.ConsultaRepository;
import com.medicare.repositories.MedicoRepository;
import com.medicare.repositories.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class RecepcaoService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    // ========================
    // VISÃO DO DIA
    // ========================
    public List<Consulta> getConsultasDeHoje() {
        return consultaRepository.findByData(LocalDate.now());
    }

    public List<Consulta> getFilaAtiva() {
        List<String> statusAtivos = Arrays.asList("CHEGOU", "AGUARDANDO", "EM_ATENDIMENTO");
        return consultaRepository.findByDataAndStatusIn(LocalDate.now(), statusAtivos);
    }

    public long countConsultasHoje() {
        return getConsultasDeHoje().size();
    }

    public long countFilaAtiva() {
        return getFilaAtiva().size();
    }

    // ========================
    // PACIENTES
    // ========================
    public List<Paciente> buscarPacientes(String busca, String convenio) {
        if ((busca == null || busca.isEmpty()) && (convenio == null || convenio.isEmpty())) {
            return pacienteRepository.findAll();
        }
        return pacienteRepository.buscar(
            (busca == null || busca.isEmpty()) ? null : busca,
            (convenio == null || convenio.isEmpty()) ? null : convenio
        );
    }

    public List<Paciente> getTodosPacientes() {
        return pacienteRepository.findAll();
    }

    public Paciente salvarPaciente(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    // ========================
    // AGENDAMENTO
    // ========================
    public List<Medico> getTodosMedicos() {
        return medicoRepository.findAll();
    }

    public Consulta salvarConsulta(Long pacienteId, Long medicoId,
                                    String dataHoraStr, String motivo,
                                    String observacoes) {
        Optional<Paciente> pacienteOpt = pacienteRepository.findById(pacienteId);
        Optional<Medico> medicoOpt = medicoRepository.findById(medicoId);

        if (!pacienteOpt.isPresent() || !medicoOpt.isPresent()) {
            throw new IllegalArgumentException("Paciente ou médico não encontrado.");
        }

        Consulta consulta = new Consulta();
        consulta.setPaciente(pacienteOpt.get());
        consulta.setMedico(medicoOpt.get());
        consulta.setDataHora(LocalDateTime.parse(dataHoraStr));
        consulta.setMotivo(motivo);
        consulta.setObservacoes(observacoes);
        consulta.setStatus("AGENDADO");

        return consultaRepository.save(consulta);
    }

    // ========================
    // FILA DE ESPERA
    // ========================
    public List<Consulta> getFilaCompleta() {
        List<String> statusVisiveis = Arrays.asList("CHEGOU", "AGUARDANDO", "EM_ATENDIMENTO", "FINALIZADO");
        return consultaRepository.findByDataAndStatusIn(LocalDate.now(), statusVisiveis);
    }

    public Consulta atualizarStatus(Long consultaId, String novoStatus) {
        Optional<Consulta> optConsulta = consultaRepository.findById(consultaId);
        if (!optConsulta.isPresent()) {
            throw new IllegalArgumentException("Consulta não encontrada: " + consultaId);
        }
        Consulta consulta = optConsulta.get();
        consulta.setStatus(novoStatus);
        return consultaRepository.save(consulta);
    }

    public Consulta confirmarChegada(Long consultaId) {
        return atualizarStatus(consultaId, "CHEGOU");
    }

    public Consulta cancelarConsulta(Long consultaId) {
        return atualizarStatus(consultaId, "CANCELADO");
    }
}
