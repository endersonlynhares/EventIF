package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.service.InscricaoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inscricoes")
public class InscricaoController {
    private final InscricaoService inscricoes;

    public InscricaoController(InscricaoService inscricoes) {
        this.inscricoes = inscricoes;
    }

    @GetMapping
    String listar(Principal usuario, Model model) {
        model.addAttribute("inscricoes", inscricoes.listar(usuario.getName()));
        return "inscricoes/lista";
    }

    @PostMapping("/atividade/{atividadeId}")
    String inscrever(@PathVariable Long atividadeId, Principal usuario, RedirectAttributes flash) {
        try {
            StatusInscricao status = inscricoes.inscrever(atividadeId, usuario.getName());
            String mensagem = status == StatusInscricao.CONFIRMADA
                    ? "Inscrição confirmada."
                    : "As vagas estão preenchidas. Você entrou na lista de espera.";
            flash.addFlashAttribute("sucesso", mensagem);
        } catch (RegraInscricaoException erro) {
            flash.addFlashAttribute("erro", erro.getMessage());
        }
        return "redirect:/inscricoes";
    }

    @PostMapping("/{inscricaoId}/cancelar")
    String cancelar(@PathVariable Long inscricaoId, Principal usuario, RedirectAttributes flash) {
        try {
            inscricoes.cancelar(inscricaoId, usuario.getName());
            flash.addFlashAttribute("sucesso", "Inscrição cancelada.");
        } catch (RegraInscricaoException erro) {
            flash.addFlashAttribute("erro", erro.getMessage());
        }
        return "redirect:/inscricoes";
    }
}
