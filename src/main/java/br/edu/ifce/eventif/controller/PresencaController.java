package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.ListaPresenca;
import br.edu.ifce.eventif.dto.PresencaForm;
import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.service.PresencaService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.HashSet;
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
@RequestMapping("/organizador/eventos/{eventoId}/atividades/{atividadeId}/inscritos")
public class PresencaController {
    private final PresencaService presencas;

    public PresencaController(PresencaService presencas) {
        this.presencas = presencas;
    }

    @GetMapping
    String listar(@PathVariable Long eventoId, @PathVariable Long atividadeId, Principal usuario, Model model) {
        ListaPresenca lista = presencas.listar(eventoId, atividadeId, usuario.getName());
        PresencaForm form = new PresencaForm();
        form.setPresentes(lista.presentes());
        model.addAttribute("presencaForm", form);
        model.addAttribute("lista", lista);
        return "organizador/inscritos";
    }

    @PostMapping
    String registrar(@PathVariable Long eventoId, @PathVariable Long atividadeId, Principal usuario,
            @Valid @ModelAttribute PresencaForm presencaForm, BindingResult resultado,
            Model model, RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            model.addAttribute("lista", presencas.listar(eventoId, atividadeId, usuario.getName()));
            return "organizador/inscritos";
        }
        try {
            presencas.registrar(eventoId, atividadeId, usuario.getName(), new HashSet<>(presencaForm.getPresentes()));
            flash.addFlashAttribute("sucesso", "Presenças atualizadas.");
        } catch (RegraInscricaoException erro) {
            flash.addFlashAttribute("erro", erro.getMessage());
        }
        return "redirect:/organizador/eventos/{eventoId}/atividades/{atividadeId}/inscritos";
    }
}
