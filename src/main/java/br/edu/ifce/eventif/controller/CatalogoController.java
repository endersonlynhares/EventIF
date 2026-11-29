package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.CatalogoService;
import br.edu.ifce.eventif.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class CatalogoController {

    private final CatalogoService catalogo;
    private final CategoriaService categorias;

    CatalogoController(CatalogoService catalogo, CategoriaService categorias) {
        this.catalogo = catalogo;
        this.categorias = categorias;
    }

    @GetMapping("/")
    String inicio(@RequestParam(defaultValue = "0") int pagina,
                  @RequestParam(required = false) Long categoria, Model model) {
        model.addAttribute("pagina", catalogo.pagina(pagina, categoria));
        model.addAttribute("categorias", categorias.listar());
        model.addAttribute("categoriaSelecionada", categoria);
        return "eventos/inicio";
    }

    @GetMapping("/eventos/{id}")
    String detalhes(@PathVariable Long id, Model model) {
        var detalhes = catalogo.detalhes(id);
        model.addAttribute("evento", detalhes.evento());
        model.addAttribute("atividades", detalhes.atividades());
        return "eventos/detalhes";
    }
}
