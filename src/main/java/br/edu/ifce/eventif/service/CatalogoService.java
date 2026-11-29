package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadePublica;
import br.edu.ifce.eventif.dto.DetalhesEvento;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private static final int TAMANHO_PAGINA = 9;

    private final EventoRepository eventos;
    private final AtividadeRepository atividades;

    CatalogoService(EventoRepository eventos, AtividadeRepository atividades) {
        this.eventos = eventos;
        this.atividades = atividades;
    }

    public Page<Evento> pagina(int pagina, Long categoria) {
        int indice = Math.clamp(pagina, 0, Integer.MAX_VALUE / TAMANHO_PAGINA);
        var pedido = PageRequest.of(indice, TAMANHO_PAGINA, Sort.by("dataInicio", "id"));
        return categoria == null
                ? eventos.findByStatus(StatusEvento.PUBLICADO, pedido)
                : eventos.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoria, pedido);
    }

    public DetalhesEvento detalhes(Long id) {
        Evento evento = eventos.findByIdAndStatus(id, StatusEvento.PUBLICADO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));

        List<AtividadePublica> programacao = atividades.listarComVagas(id, StatusInscricao.CONFIRMADA).stream()
                .map(atividade -> new AtividadePublica(atividade.getId(), atividade.getTitulo(),
                        atividade.getTipo(), atividade.getMinistrante(),
                        atividade.getInicio(), atividade.getFim(), atividade.getCargaHoraria(),
                        atividade.getVagasRestantes()))
                .toList();
        return new DetalhesEvento(evento, programacao);
    }
}
