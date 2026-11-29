package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.AtividadeForm;
import br.edu.ifce.eventif.exception.RegraEventoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.service.AtividadeService;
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
@RequestMapping("/organizador/eventos/{eventoId}/atividades")
class OrganizadorAtividadeController {

    private static final String LISTA = "redirect:/organizador/eventos/{eventoId}/atividades";

    private final EventoService eventos;
    private final AtividadeService atividades;

    OrganizadorAtividadeController(EventoService eventos, AtividadeService atividades) {
        this.eventos = eventos;
        this.atividades = atividades;
    }

    @GetMapping
    String listar(@PathVariable Long eventoId, Principal principal, Model model) {
        var resultado = eventos.listarAtividades(eventoId, principal.getName());
        model.addAttribute("evento", resultado.evento());
        model.addAttribute("atividades", resultado.atividades());
        return "organizador/atividades";
    }

    @GetMapping("/nova")
    String nova(@PathVariable Long eventoId, Principal principal, Model model) {
        Evento evento = eventos.eventoDoOrganizador(eventoId, principal.getName());
        model.addAttribute("formulario", new AtividadeForm(null, null, null, null, null, null, null));
        return formulario(evento, null, model);
    }

    @GetMapping("/{id}/editar")
    String editar(@PathVariable Long eventoId, @PathVariable Long id, Principal principal, Model model) {
        Atividade atividade = eventos.atividadeDoOrganizador(eventoId, id, principal.getName());
        model.addAttribute("formulario", AtividadeForm.de(atividade));
        return formulario(atividade.getEvento(), id, model);
    }

    @PostMapping
    String criar(@PathVariable Long eventoId, @Valid @ModelAttribute("formulario") AtividadeForm dados,
                 BindingResult erros, Principal principal, Model model, RedirectAttributes flash) {
        if (!erros.hasErrors()) {
            try {
                atividades.criar(eventoId, dados, principal.getName());
                flash.addFlashAttribute("sucesso", "Atividade criada.");
                return LISTA;
            } catch (RegraEventoException regra) {
                erros.rejectValue(regra.campo(), "regraAtividade", regra.getMessage());
            }
        }
        return formulario(eventos.eventoDoOrganizador(eventoId, principal.getName()), null, model);
    }

    @PostMapping("/{id}")
    String atualizar(@PathVariable Long eventoId, @PathVariable Long id,
                     @Valid @ModelAttribute("formulario") AtividadeForm dados, BindingResult erros,
                     Principal principal, Model model, RedirectAttributes flash) {
        if (!erros.hasErrors()) {
            try {
                atividades.atualizar(eventoId, id, dados, principal.getName());
                flash.addFlashAttribute("sucesso", "Atividade atualizada.");
                return LISTA;
            } catch (RegraEventoException regra) {
                erros.rejectValue(regra.campo(), "regraAtividade", regra.getMessage());
            }
        }
        Atividade atividade = eventos.atividadeDoOrganizador(eventoId, id, principal.getName());
        return formulario(atividade.getEvento(), id, model);
    }

    @PostMapping("/{id}/excluir")
    String excluir(@PathVariable Long eventoId, @PathVariable Long id, Principal principal,
                   RedirectAttributes flash) {
        atividades.excluir(eventoId, id, principal.getName());
        flash.addFlashAttribute("sucesso", "Atividade excluída.");
        return LISTA;
    }

    private String formulario(Evento evento, Long atividadeId, Model model) {
        model.addAttribute("evento", evento);
        model.addAttribute("atividadeId", atividadeId);
        model.addAttribute("tipos", TipoAtividade.values());
        return "organizador/atividade-form";
    }
}
