package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.service.CertificadoService;
import java.io.IOException;
import java.security.Principal;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/certificados")
public class CertificadoController {
    private final CertificadoService certificados;

    public CertificadoController(CertificadoService certificados) {
        this.certificados = certificados;
    }

    @GetMapping("/{eventoId}")
    String exibir(@PathVariable Long eventoId, Principal usuario, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("certificado", certificados.gerar(eventoId, usuario.getName()));
            return "certificados/exibir";
        } catch (RegraInscricaoException erro) {
            flash.addFlashAttribute("erro", erro.getMessage());
            return "redirect:/inscricoes";
        }
    }

    @GetMapping("/{eventoId}/pdf")
    Object baixar(@PathVariable Long eventoId, Principal usuario, RedirectAttributes flash) throws IOException {
        try {
            var certificado = certificados.gerar(eventoId, usuario.getName());
            String nome = "certificado-evento-" + eventoId + ".pdf";
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .cacheControl(CacheControl.noStore())
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
                    .body(certificados.pdf(certificado));
        } catch (RegraInscricaoException erro) {
            flash.addFlashAttribute("erro", erro.getMessage());
            return "redirect:/inscricoes";
        }
    }
}
