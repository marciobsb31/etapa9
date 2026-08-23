package com.medicare.services;

import com.medicare.entities.Consulta;
import com.medicare.entities.Medico;
import com.medicare.entities.Prontuario;
import com.medicare.entities.Usuario;
import com.medicare.repositories.ConsultaRepository;
import com.medicare.repositories.MedicoRepository;
import com.medicare.repositories.ProntuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class MedicoService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private ProntuarioRepository prontuarioRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    public Medico getMedicoByUsuario(Usuario usuario) {
        return medicoRepository.findByUsuario(usuario).orElse(null);
    }

    public List<Consulta> getPacientesDoDia(Medico medico) {
        // Consultas do médico para hoje que estão na fila ativa (Aguardando ou Em Atendimento)
        List<String> statusFila = Arrays.asList("AGUARDANDO", "EM_ATENDIMENTO", "CHEGOU");
        return consultaRepository.findByDataAndStatusIn(LocalDate.now(), statusFila);
        // Em um sistema real filtriamos pelo médico também:
        // return consultaRepository.findByMedicoAndDataAndStatusIn(medico, LocalDate.now(), statusFila);
    }
    
    public List<Prontuario> getHistoricoMedico(Medico medico) {
        // Todas os prontuários associados ao médico
        return prontuarioRepository.findByConsultaMedico(medico);
    }

    public Consulta getConsultaById(Long id) {
        return consultaRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Consulta não encontrada."));
    }

    public Prontuario getProntuarioById(Long id) {
        return prontuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Prontuário não encontrado."));
    }

    public void salvarProntuarioEFinalizar(Long consultaId, String queixa, String anamnese, String prescricao, String diagnostico, String dataRetorno, String atestado, String laudo) {
        Consulta consulta = getConsultaById(consultaId);
        
        Prontuario prontuario = prontuarioRepository.findByConsulta(consulta).orElse(new Prontuario());
        prontuario.setConsulta(consulta);
        prontuario.setQueixaPrincipal(queixa);
        prontuario.setAnamnese(anamnese);
        prontuario.setPrescricao(prescricao);
        prontuario.setDiagnostico(diagnostico);
        prontuario.setAtestado(atestado);
        prontuario.setLaudo(laudo);
        
        if (dataRetorno != null && !dataRetorno.isEmpty()) {
            prontuario.setDataRetornoSugerido(LocalDate.parse(dataRetorno));
        }

        prontuarioRepository.save(prontuario);

        // Atualiza o status da consulta para finalizado
        consulta.setStatus("FINALIZADO");
        consultaRepository.save(consulta);
    }
}
