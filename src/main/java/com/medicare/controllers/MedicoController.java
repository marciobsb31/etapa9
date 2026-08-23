package com.medicare.controllers;

import com.medicare.entities.Consulta;
import com.medicare.entities.Medico;
import com.medicare.entities.Prontuario;
import com.medicare.entities.Usuario;
import com.medicare.services.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/medico")
public class MedicoController {

    @Autowired
    private MedicoService medicoService;

    // Recupera o médico logado a partir da sessão
    private Medico getMedicoLogado(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        if (usuario == null) return null;
        return medicoService.getMedicoByUsuario(usuario);
    }

    // ==========================
    // MEUS PACIENTES (DASHBOARD)
    // ==========================
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        Medico medico = getMedicoLogado(session);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        if (medico != null) {
            List<Consulta> pacientesFila = medicoService.getPacientesDoDia(medico);
            model.addAttribute("pacientesFila", pacientesFila);
        }
        
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Médico");
        return "dashboard-medico";
    }

    // ==========================
    // ATENDIMENTO
    // ==========================
    @GetMapping("/atendimento")
    public String atendimentoSemId() {
        // Se acessar sem ID, volta para o dashboard
        return "redirect:/medico/dashboard";
    }

    @GetMapping("/atendimento/{consultaId}")
    public String iniciarAtendimento(@PathVariable Long consultaId, Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        
        try {
            Consulta consulta = medicoService.getConsultaById(consultaId);
            model.addAttribute("consulta", consulta);
            model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Médico");
            return "atendimento";
        } catch (Exception e) {
            return "redirect:/medico/dashboard";
        }
    }

    @PostMapping("/atendimento/salvar")
    public String salvarProntuario(@RequestParam Long consultaId,
                                   @RequestParam String queixaPrincipal,
                                   @RequestParam String anamnese,
                                   @RequestParam(required = false) String prescricao,
                                   @RequestParam(required = false) String diagnostico,
                                   @RequestParam(required = false) String atestado,
                                   @RequestParam(required = false) String laudo,
                                   @RequestParam(required = false) String dataRetorno,
                                   RedirectAttributes ra) {
        try {
            medicoService.salvarProntuarioEFinalizar(consultaId, queixaPrincipal, anamnese, prescricao, diagnostico, dataRetorno, atestado, laudo);
            ra.addFlashAttribute("sucesso", "Atendimento finalizado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao salvar prontuário: " + e.getMessage());
        }
        return "redirect:/medico/dashboard";
    }

    // ==========================
    // HISTÓRICO
    // ==========================
    @GetMapping("/historico")
    public String historico(Model model, HttpSession session) {
        Medico medico = getMedicoLogado(session);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        if (medico != null) {
            List<Prontuario> historico = medicoService.getHistoricoMedico(medico);
            model.addAttribute("historico", historico);
        }
        
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Médico");
        return "historico-clinico";
    }

    // ==========================
    // IMPRESSÃO DE DOCUMENTOS
    // ==========================
    @GetMapping("/imprimir/{tipo}/{prontuarioId}")
    public String imprimirDocumento(@PathVariable String tipo, @PathVariable Long prontuarioId, Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        if (usuario == null) return "redirect:/login";
        
        try {
            Prontuario prontuario = medicoService.getProntuarioById(prontuarioId);
            model.addAttribute("prontuario", prontuario);
            model.addAttribute("tipo", tipo); // "receita", "atestado", ou "laudo"
            return "imprimir-documento";
        } catch (Exception e) {
            return "redirect:/medico/historico";
        }
    }
}
