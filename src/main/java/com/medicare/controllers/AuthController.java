package com.medicare.controllers;

import com.medicare.entities.Usuario;
import com.medicare.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    @GetMapping({"/", "/login"})
    public String login(@RequestParam(required = false) String erro, Model model) {
        if (erro != null) {
            model.addAttribute("erro", "E-mail ou senha inválidos. Verifique suas credenciais.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String realizarLogin(@RequestParam String email,
                                @RequestParam String password,
                                @RequestParam String perfil,
                                HttpSession session,
                                Model model) {

        // Valida campos obrigatórios
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            model.addAttribute("erro", "Preencha todos os campos.");
            return "login";
        }

        // Autentica contra o banco de dados
        Usuario usuario = authService.autenticar(email, password);

        if (usuario == null) {
            model.addAttribute("erro", "E-mail ou senha incorretos. Verifique suas credenciais.");
            return "login";
        }

        // Verifica se o perfil selecionado bate com o perfil do usuário no banco
        if (!usuario.getPerfil().equalsIgnoreCase(perfil)) {
            model.addAttribute("erro", "Perfil de acesso incorreto para este usuário.");
            return "login";
        }

        // Salva o usuário autenticado na sessão
        session.setAttribute("usuarioLogado", usuario);
        session.setAttribute("nomeUsuario", usuario.getNome());
        session.setAttribute("perfilUsuario", usuario.getPerfil());

        // Redireciona para o dashboard do perfil
        switch (usuario.getPerfil().toUpperCase()) {
            case "ADMINISTRADOR":
                return "redirect:/admin/dashboard";
            case "MEDICO":
                return "redirect:/medico/dashboard";
            default:
                return "redirect:/recepcao/visao-dia";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}
