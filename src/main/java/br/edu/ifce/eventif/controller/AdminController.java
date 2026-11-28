package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CategoriaForm;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
class AdminController {
    private final CategoriaService categorias;
    private final UsuarioService usuarios;

    AdminController(CategoriaService categorias, UsuarioService usuarios) {
        this.categorias = categorias;
        this.usuarios = usuarios;
    }

    @GetMapping({"", "/categorias"})
    String categorias(Model model) {
        model.addAttribute("categorias", categorias.listar());
        model.addAttribute("categoria", new CategoriaForm(""));
        return "admin/categorias";
    }

    @PostMapping("/categorias")
    String criarCategoria(@Valid @ModelAttribute("categoria") CategoriaForm form, BindingResult erros,
                          Model model, RedirectAttributes mensagens) {
        salvar(null, form, erros);
        if (erros.hasErrors()) {
            model.addAttribute("categorias", categorias.listar());
            return "admin/categorias";
        }

        mensagens.addFlashAttribute("sucesso", "Categoria criada.");
        return "redirect:/admin/categorias";
    }

    @GetMapping("/categorias/{id}/editar")
    String editarCategoria(@PathVariable Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("categoria", new CategoriaForm(categorias.buscar(id).getNome()));
        return "admin/categoria-form";
    }

    @PostMapping("/categorias/{id}/editar")
    String salvarCategoria(@PathVariable Long id, @Valid @ModelAttribute("categoria") CategoriaForm form,
                           BindingResult erros, Model model, RedirectAttributes mensagens) {
        salvar(id, form, erros);
        if (erros.hasErrors()) {
            model.addAttribute("id", id);
            return "admin/categoria-form";
        }

        mensagens.addFlashAttribute("sucesso", "Categoria atualizada.");
        return "redirect:/admin/categorias";
    }

    private void salvar(Long id, CategoriaForm form, BindingResult erros) {
        if (!erros.hasErrors()) {
            try {
                categorias.salvar(id, form.nome());
            } catch (IllegalArgumentException e) {
                erros.rejectValue("nome", "categoria.nome.indisponivel", e.getMessage());
            }
        }
    }

    @PostMapping("/categorias/{id}/excluir")
    String excluirCategoria(@PathVariable Long id, RedirectAttributes mensagens) {
        try {
            categorias.excluir(id);
            mensagens.addFlashAttribute("sucesso", "Categoria excluída.");
        } catch (IllegalStateException e) {
            mensagens.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/categorias";
    }

    @GetMapping("/usuarios")
    String usuarios(Model model) {
        model.addAttribute("usuarios", usuarios.listar());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/organizador")
    String alterarOrganizador(@PathVariable Long id, @RequestParam boolean conceder, RedirectAttributes mensagens) {
        try {
            usuarios.alterarOrganizador(id, conceder);
            mensagens.addFlashAttribute("sucesso",
                    conceder ? "Perfil de organizador concedido." : "Perfil de organizador retirado.");
        } catch (IllegalStateException e) {
            mensagens.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
