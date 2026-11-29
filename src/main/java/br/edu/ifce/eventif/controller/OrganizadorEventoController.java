package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.EventoForm;
import br.edu.ifce.eventif.exception.RegraEventoException;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador/eventos")
class OrganizadorEventoController {

    private static final String LISTA = "redirect:/organizador/eventos";

    private final EventoService eventos;
    private final CategoriaService categorias;

    OrganizadorEventoController(EventoService eventos, CategoriaService categorias) {
        this.eventos = eventos;
        this.categorias = categorias;
    }

    @GetMapping
    String listar(Principal principal, Model model) {
        model.addAttribute("eventos", eventos.eventosDoOrganizador(principal.getName()));
        return "organizador/eventos";
    }

    @GetMapping("/novo")
    String novo(Model model) {
        model.addAttribute("formulario", new EventoForm(null, null, null, null, null, null));
        return formulario(null, model);
    }

    @GetMapping("/{id}/editar")
    String editar(@PathVariable Long id, Principal principal, Model model) {
        Evento evento = eventos.eventoDoOrganizador(id, principal.getName());
        model.addAttribute("formulario", EventoForm.de(evento));
        return formulario(id, model);
    }

    @PostMapping
    String criar(@Valid @ModelAttribute("formulario") EventoForm dados, BindingResult erros,
                 Principal principal, Model model, RedirectAttributes flash) {
        if (erros.hasErrors()) {
            return formulario(null, model);
        }
        try {
            eventos.criar(dados, principal.getName());
        } catch (RegraEventoException regra) {
            erros.rejectValue(regra.campo(), "regraEvento", regra.getMessage());
            return formulario(null, model);
        }
        flash.addFlashAttribute("sucesso", "Evento criado em rascunho.");
        return LISTA;
    }

    @PostMapping("/{id}")
    String atualizar(@PathVariable Long id, @Valid @ModelAttribute("formulario") EventoForm dados,
                     BindingResult erros, Principal principal, Model model, RedirectAttributes flash) {
        if (erros.hasErrors()) {
            eventos.eventoDoOrganizador(id, principal.getName());
            return formulario(id, model);
        }
        try {
            eventos.atualizar(id, dados, principal.getName());
        } catch (RegraEventoException regra) {
            erros.rejectValue(regra.campo(), "regraEvento", regra.getMessage());
            return formulario(id, model);
        }
        flash.addFlashAttribute("sucesso", "Evento atualizado.");
        return LISTA;
    }

    @PostMapping("/{id}/{acao:publicar|encerrar}")
    String alterarStatus(@PathVariable Long id, @PathVariable String acao,
                         Principal principal, RedirectAttributes flash) {
        try {
            if (acao.equals("publicar")) {
                eventos.publicar(id, principal.getName());
                flash.addFlashAttribute("sucesso", "Evento publicado.");
            } else {
                eventos.encerrar(id, principal.getName());
                flash.addFlashAttribute("sucesso", "Evento encerrado.");
            }
        } catch (RegraEventoException regra) {
            flash.addFlashAttribute("erro", regra.getMessage());
        }
        return LISTA;
    }

    @PostMapping("/{id}/excluir")
    String excluir(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        eventos.excluir(id, principal.getName());
        flash.addFlashAttribute("sucesso", "Evento excluído.");
        return LISTA;
    }

    private String formulario(Long id, Model model) {
        model.addAttribute("eventoId", id);
        model.addAttribute("categorias", categorias.listar());
        return "organizador/evento-form";
    }
}
