package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CadastroForm;
import br.edu.ifce.eventif.dto.LoginForm;
import br.edu.ifce.eventif.exception.CadastroInvalidoException;
import br.edu.ifce.eventif.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class ContaController {
    private final UsuarioService usuarios;

    ContaController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/login")
    String login(Model model) {
        model.addAttribute("credenciais", new LoginForm("", ""));
        return "usuarios/login";
    }

    @GetMapping("/cadastro")
    String formulario(Model model) {
        model.addAttribute("cadastro", new CadastroForm("", "", ""));
        return "usuarios/cadastro";
    }

    @PostMapping("/cadastro")
    String cadastrar(@Valid @ModelAttribute("cadastro") CadastroForm form, BindingResult erros,
                     RedirectAttributes mensagens) {
        if (erros.hasErrors()) {
            return "usuarios/cadastro";
        }
        try {
            usuarios.cadastrar(form.nome(), form.email(), form.senha());
        } catch (CadastroInvalidoException e) {
            erros.rejectValue(e.campo(), "cadastro.invalido", e.getMessage());
            return "usuarios/cadastro";
        }

        mensagens.addFlashAttribute("sucesso", "Conta criada. Entre com seu e-mail e senha.");
        return "redirect:/login";
    }
}
