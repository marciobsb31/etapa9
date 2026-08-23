package com.medicare.controllers;

import com.medicare.entities.Consulta;
import com.medicare.entities.Paciente;
import com.medicare.entities.Usuario;
import com.medicare.repositories.ConsultaRepository;
import com.medicare.repositories.PacienteRepository;
import com.medicare.repositories.PagamentoRepository;
import com.medicare.services.RecepcaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/recepcao")
public class RecepcaoController {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private com.medicare.repositories.EspecialidadeRepository especialidadeRepository;

    @Autowired
    private com.medicare.repositories.ConvenioRepository convenioRepository;

    @Autowired
    private ConsultaRepository consultaRepository;
    
    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private RecepcaoService recepcaoService;

    // ==========================
    // VISÃO DO DIA
    // ==========================
    @GetMapping("/visao-dia")
    public String visaoDia(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");

        List<Consulta> consultasHoje = recepcaoService.getConsultasDeHoje();
        List<Consulta> filaAtiva = recepcaoService.getFilaAtiva();

        model.addAttribute("totalConsultas", consultasHoje.size());
        model.addAttribute("pacientesAguardando", filaAtiva.stream().filter(c -> c.getStatus().equals("AGUARDANDO")).count());
        model.addAttribute("emAtendimento", filaAtiva.stream().filter(c -> c.getStatus().equals("EM_ATENDIMENTO")).count());
        model.addAttribute("cancelamentos", consultasHoje.stream().filter(c -> c.getStatus().equals("CANCELADO")).count());

        model.addAttribute("proximasConsultas", consultasHoje);
        
        return "dashboard-recepcao";
    }

    // ==========================
    // PACIENTES
    // ==========================
    @GetMapping("/pacientes")
    public String pacientes(@RequestParam(required = false) String busca,
                            @RequestParam(required = false) String convenio,
                            Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");

        List<Paciente> pacientes;
        if (busca != null && !busca.isEmpty()) {
            pacientes = pacienteRepository.findByNomeContainingIgnoreCase(busca);
        } else {
            pacientes = pacienteRepository.findAll();
        }
        
        if (convenio != null && !convenio.isEmpty() && !convenio.equals("Todos")) {
            pacientes = pacientes.stream()
                .filter(p -> convenio.equalsIgnoreCase(p.getConvenio()))
                .collect(java.util.stream.Collectors.toList());
        }

        model.addAttribute("pacientes", pacientes);
        return "pacientes";
    }

    @GetMapping("/pacientes/novo")
    public String novoPaciente(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");
        return "cadastro-paciente";
    }

    @PostMapping("/pacientes/salvar")
    public String salvarPaciente(@RequestParam String nome,
                                 @RequestParam String cpf,
                                 @RequestParam String dataNascimento,
                                 @RequestParam String telefone,
                                 @RequestParam(required = false) String email,
                                 @RequestParam String convenio,
                                 @RequestParam(required = false) String carteirinha,
                                 @RequestParam(required = false) String validadeCarteirinha,
                                 RedirectAttributes ra) {
        try {
            Paciente p = new Paciente();
            p.setNome(nome);
            p.setCpf(cpf);
            p.setDataNascimento(LocalDate.parse(dataNascimento));
            p.setTelefone(telefone);
            p.setEmail(email);
            p.setConvenio(convenio);
            p.setCarteirinha(carteirinha);
            
            if (validadeCarteirinha != null && !validadeCarteirinha.isEmpty()) {
                p.setValidadeCarteirinha(LocalDate.parse(validadeCarteirinha + "-01"));
            }

            recepcaoService.salvarPaciente(p);
            ra.addFlashAttribute("mensagem", "Paciente " + nome + " cadastrado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("mensagem", "Erro ao cadastrar paciente: " + e.getMessage());
        }
        return "redirect:/recepcao/pacientes";
    }

    // ==========================
    // AGENDA E NOVO AGENDAMENTO
    // ==========================
    @GetMapping("/agenda")
    public String agenda(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");
        model.addAttribute("agendamentos", recepcaoService.getConsultasDeHoje());
        return "agenda";
    }

    @GetMapping("/agenda/novo")
    public String novoAgendamento(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");
        
        model.addAttribute("pacientes", recepcaoService.getTodosPacientes());
        model.addAttribute("medicos", recepcaoService.getTodosMedicos());
        model.addAttribute("especialidades", especialidadeRepository.findAll());
        model.addAttribute("convenios", convenioRepository.findAll());
        
        return "novo-agendamento";
    }

    @PostMapping("/agenda/salvar")
    public String salvarAgendamento(@RequestParam Long pacienteId,
                                    @RequestParam Long medicoId,
                                    @RequestParam String dataConsulta,
                                    @RequestParam String horario,
                                    @RequestParam String tipo,
                                    @RequestParam(required = false) String observacoes,
                                    RedirectAttributes ra) {
        try {
            String dataHoraStr = dataConsulta + "T" + horario;
            recepcaoService.salvarConsulta(pacienteId, medicoId, dataHoraStr, tipo, observacoes);
            ra.addFlashAttribute("mensagem", "Agendamento realizado com sucesso!");
            return "redirect:/recepcao/agenda";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao agendar consulta: " + e.getMessage());
            return "redirect:/recepcao/agenda/novo";
        }
    }

    // ==========================
    // FILA DE ESPERA
    // ==========================
    @GetMapping("/fila")
    public String fila(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");
        model.addAttribute("fila", recepcaoService.getFilaCompleta());
        return "fila-espera";
    }

    @PostMapping("/fila/avancar/{id}")
    public String avancarFila(@PathVariable Long id, @RequestParam String novoStatus) {
        recepcaoService.atualizarStatus(id, novoStatus);
        return "redirect:/recepcao/fila";
    }

    @PostMapping("/fila/cancelar/{id}")
    public String cancelarFila(@PathVariable Long id) {
        recepcaoService.cancelarConsulta(id);
        return "redirect:/recepcao/fila";
    }
    
    @PostMapping("/agenda/chegou/{id}")
    public String confirmarChegada(@PathVariable Long id) {
        recepcaoService.confirmarChegada(id);
        return "redirect:/recepcao/agenda";
    }

    // ==========================
    // PAGAMENTOS
    // ==========================
    @GetMapping("/pagamentos/{id}")
    public String pagamentos(@PathVariable Long id, Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        Consulta consulta = consultaRepository.findById(id).orElseThrow(() -> new RuntimeException("Consulta não encontrada"));
        
        java.math.BigDecimal valorPrevisto = new java.math.BigDecimal("250.00");
        if (consulta.getConvenio() != null && !consulta.getConvenio().equalsIgnoreCase("Particular")) {
            valorPrevisto = new java.math.BigDecimal("0.00");
        }
        
        model.addAttribute("consulta", consulta);
        model.addAttribute("valorPrevisto", valorPrevisto);
        model.addAttribute("nomeUsuario", usuario != null ? usuario.getNome() : "Recepção");
        return "registrar-pagamento";
    }

    @PostMapping("/pagamentos/salvar")
    public String salvarPagamento(@RequestParam Long consultaId,
                                  @RequestParam java.math.BigDecimal valorPrevisto,
                                  @RequestParam("valores") List<java.math.BigDecimal> valores,
                                  @RequestParam("metodos") List<String> metodos,
                                  @RequestParam(required = false) String observacao,
                                  RedirectAttributes ra) {
        try {
            Consulta c = consultaRepository.findById(consultaId).orElseThrow(() -> new RuntimeException("Consulta não encontrada"));
            
            java.math.BigDecimal totalRecebido = java.math.BigDecimal.ZERO;
            if (valores != null) {
                for (java.math.BigDecimal valor : valores) {
                    if (valor != null) {
                        totalRecebido = totalRecebido.add(valor);
                    }
                }
            }
            
            // Aceita uma margem de erro pequena por conta de decimais JS vs Java (0.01)
            if (totalRecebido.subtract(valorPrevisto).abs().compareTo(new java.math.BigDecimal("0.01")) > 0) {
                ra.addFlashAttribute("erro", "O valor total recebido deve ser exatamente igual ao valor cobrado (R$ " + valorPrevisto + "). Total informado: R$ " + totalRecebido);
                return "redirect:/recepcao/pagamentos/" + consultaId;
            }

            if (valores != null && metodos != null && valores.size() == metodos.size()) {
                for (int i = 0; i < valores.size(); i++) {
                    java.math.BigDecimal v = valores.get(i);
                    String m = metodos.get(i);
                    if (v != null && v.compareTo(java.math.BigDecimal.ZERO) > 0) {
                        com.medicare.entities.Pagamento p = new com.medicare.entities.Pagamento();
                        p.setConsulta(c);
                        p.setValorPrevisto(i == 0 ? valorPrevisto : java.math.BigDecimal.ZERO); // Evita duplicar previsão no financeiro
                        p.setValorRecebido(v);
                        p.setFormaPagamento(m);
                        p.setStatus("PAGO");
                        p.setObservacao(observacao);
                        p.setDataPagamento(LocalDateTime.now());
                        pagamentoRepository.save(p);
                    }
                }
            }
            
            ra.addFlashAttribute("mensagem", "Pagamentos registrados com sucesso!");
            return "redirect:/recepcao/fila";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao registrar pagamentos: " + e.getMessage());
            return "redirect:/recepcao/pagamentos/" + consultaId;
        }
    }
}
