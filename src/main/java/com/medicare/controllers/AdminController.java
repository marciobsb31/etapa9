package com.medicare.controllers;

import com.medicare.entities.Consulta;
import com.medicare.entities.Usuario;
import com.medicare.repositories.ConsultaRepository;
import com.medicare.repositories.MedicoRepository;
import com.medicare.repositories.PacienteRepository;
import com.medicare.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ConsultaRepository consultaRepository;
    
    @Autowired
    private PacienteRepository pacienteRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private com.medicare.repositories.PagamentoRepository pagamentoRepository;

    @Autowired
    private com.medicare.repositories.EspecialidadeRepository especialidadeRepository;
    
    @Autowired
    private com.medicare.repositories.ConvenioRepository convenioRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Administrador");

        // Consultas do dia
        List<Consulta> consultasHoje = consultaRepository.findByData(LocalDate.now());
        long realizadas = consultasHoje.stream().filter(c -> c.getStatus().equals("FINALIZADO")).count();
        long pendentes = consultasHoje.stream().filter(c -> !c.getStatus().equals("FINALIZADO") && !c.getStatus().equals("CANCELADO")).count();

        model.addAttribute("totalConsultasHoje", consultasHoje.size());
        model.addAttribute("consultasRealizadas", realizadas);
        model.addAttribute("consultasPendentes", pendentes);

        // Pacientes novos (simplificado: total de pacientes)
        model.addAttribute("totalPacientes", pacienteRepository.count());

        // Fila do dia
        List<String> statusFila = Arrays.asList("AGUARDANDO", "EM_ATENDIMENTO", "CHEGOU");
        List<Consulta> filaAndamento = consultaRepository.findByDataAndStatusIn(LocalDate.now(), statusFila);
        model.addAttribute("filaAndamento", filaAndamento);

        return "dashboard-admin";
    }

    @GetMapping("/funcionarios")
    public String funcionarios(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Administrador");
        
        // Retorna todos os usuários
        model.addAttribute("usuarios", usuarioRepository.findAll());
        return "funcionarios";
    }

    @PostMapping("/funcionarios/salvar")
    public String salvarFuncionario(@RequestParam String nome,
                                    @RequestParam String email,
                                    @RequestParam String senha,
                                    @RequestParam String perfil,
                                    org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            Usuario novo = new Usuario();
            novo.setNome(nome);
            novo.setEmail(email);
            novo.setSenha(senha); // Num sistema real, usar hash (BCrypt)
            novo.setPerfil(perfil.toUpperCase());
            novo.setStatus("ATIVO");
            usuarioRepository.save(novo);
            ra.addFlashAttribute("sucesso", "Funcionário cadastrado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao cadastrar funcionário: " + e.getMessage());
        }
        return "redirect:/admin/funcionarios";
    }

    @PostMapping("/funcionarios/status/{id}")
    public String alterarStatusFuncionario(@org.springframework.web.bind.annotation.PathVariable Long id,
                                           @RequestParam String novoStatus,
                                           org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
            u.setStatus(novoStatus.toUpperCase());
            usuarioRepository.save(u);
            ra.addFlashAttribute("sucesso", "Status do funcionário alterado para " + novoStatus);
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao alterar status: " + e.getMessage());
        }
        return "redirect:/admin/funcionarios";
    }

    @GetMapping("/medicos")
    public String medicos(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Administrador");
        
        model.addAttribute("medicos", medicoRepository.findAll());
        return "medicos";
    }

    @PostMapping("/medicos/salvar")
    public String salvarMedico(@RequestParam String nome,
                               @RequestParam String especialidade,
                               @RequestParam String crm,
                               @RequestParam String telefone,
                               @RequestParam(required = false) String email,
                               org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            // First, create the corresponding Usuario for the doctor to login
            Usuario u = new Usuario();
            u.setNome(nome);
            u.setEmail(email != null && !email.isEmpty() ? email : crm + "@medicare.com"); // Generate email if empty
            u.setSenha(crm); // Default password as CRM
            u.setPerfil("MEDICO");
            u.setStatus("ATIVO");
            usuarioRepository.save(u);

            // Now create the Medico profile
            com.medicare.entities.Medico m = new com.medicare.entities.Medico();
            m.setUsuario(u);
            m.setEspecialidade(especialidade);
            m.setCrm(crm);
            m.setTelefone(telefone);
            medicoRepository.save(m);
            ra.addFlashAttribute("sucesso", "Médico cadastrado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao cadastrar médico: " + e.getMessage());
        }
        return "redirect:/admin/medicos";
    }

    @PostMapping("/medicos/editar")
    public String editarMedico(@RequestParam Long id,
                               @RequestParam String nome,
                               @RequestParam String especialidade,
                               @RequestParam String crm,
                               @RequestParam String telefone,
                               @RequestParam(required = false) String email,
                               org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            com.medicare.entities.Medico m = medicoRepository.findById(id).orElseThrow(() -> new RuntimeException("Médico não encontrado"));
            
            // Update Medico data
            m.setEspecialidade(especialidade);
            m.setCrm(crm);
            m.setTelefone(telefone);
            
            // Update linked Usuario data
            Usuario u = m.getUsuario();
            if (u != null) {
                u.setNome(nome);
                if (email != null && !email.isEmpty()) u.setEmail(email);
                usuarioRepository.save(u);
            }
            
            medicoRepository.save(m);
            ra.addFlashAttribute("sucesso", "Médico atualizado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao atualizar médico: " + e.getMessage());
        }
        return "redirect:/admin/medicos";
    }

    @PostMapping("/medicos/excluir/{id}")
    public String excluirMedico(@org.springframework.web.bind.annotation.PathVariable Long id,
                                org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            medicoRepository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Médico removido com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao excluir médico (pode estar vinculado a consultas): " + e.getMessage());
        }
        return "redirect:/admin/medicos";
    }

    @GetMapping("/cadastros")
    public String cadastrosBasicos(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Administrador");
        
        model.addAttribute("especialidades", especialidadeRepository.findAll());
        model.addAttribute("convenios", convenioRepository.findAll());
        
        return "cadastros-basicos";
    }

    @PostMapping("/cadastros/especialidade/salvar")
    public String salvarEspecialidade(@RequestParam String nome,
                                      org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            com.medicare.entities.Especialidade esp = new com.medicare.entities.Especialidade();
            esp.setNome(nome);
            esp.setStatus("ATIVO");
            especialidadeRepository.save(esp);
            ra.addFlashAttribute("sucesso", "Especialidade salva com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao salvar especialidade: " + e.getMessage());
        }
        return "redirect:/admin/cadastros";
    }

    @PostMapping("/cadastros/especialidade/excluir/{id}")
    public String excluirEspecialidade(@org.springframework.web.bind.annotation.PathVariable Long id,
                                       org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            especialidadeRepository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Especialidade excluída com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao excluir especialidade.");
        }
        return "redirect:/admin/cadastros";
    }

    @PostMapping("/cadastros/convenio/salvar")
    public String salvarConvenio(@RequestParam String nome,
                                  org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            com.medicare.entities.Convenio conv = new com.medicare.entities.Convenio();
            conv.setNome(nome);
            conv.setStatus("ATIVO");
            convenioRepository.save(conv);
            ra.addFlashAttribute("sucesso", "Convênio salvo com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao salvar convênio: " + e.getMessage());
        }
        return "redirect:/admin/cadastros";
    }

    @PostMapping("/cadastros/convenio/excluir/{id}")
    public String excluirConvenio(@org.springframework.web.bind.annotation.PathVariable Long id,
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            convenioRepository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Convênio excluído com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao excluir convênio.");
        }
        return "redirect:/admin/cadastros";
    }

    @GetMapping("/relatorios")
    public String relatorios(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Administrador");
        
        List<com.medicare.entities.Pagamento> pagamentos = pagamentoRepository.findAll();
        
        java.math.BigDecimal total = pagamentos.stream()
            .map(com.medicare.entities.Pagamento::getValorRecebido)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            
        model.addAttribute("totalFaturamento", total);
        model.addAttribute("qtdPagamentos", pagamentos.size());
        
        long consultasAgendadas = consultaRepository.count();
        long consultasRealizadas = consultaRepository.findAll().stream().filter(c -> "FINALIZADO".equals(c.getStatus())).count();
        long cancelamentos = consultaRepository.findAll().stream().filter(c -> "CANCELADO".equals(c.getStatus())).count();
        
        model.addAttribute("consultasAgendadas", consultasAgendadas);
        model.addAttribute("consultasRealizadas", consultasRealizadas);
        model.addAttribute("cancelamentos", cancelamentos);
        
        return "relatorios-financeiros";
    }
}
