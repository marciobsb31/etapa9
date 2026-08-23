package com.medicare.services;

import com.medicare.entities.Consulta;
import com.medicare.entities.Prontuario;
import com.medicare.repositories.ConsultaRepository;
import com.medicare.repositories.ProntuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProntuarioService {

    @Autowired
    private ProntuarioRepository prontuarioRepository;

    @Autowired
    private ConsultaRepository consultaRepository;

    public Prontuario salvarProntuario(Prontuario prontuario) {
        // Ao salvar o prontuário, a consulta associada deve ser dada como FINALIZADA
        Consulta consulta = prontuario.getConsulta();
        if (consulta != null) {
            consulta.setStatus("FINALIZADO");
            consultaRepository.save(consulta);
        }
        return prontuarioRepository.save(prontuario);
    }
}
