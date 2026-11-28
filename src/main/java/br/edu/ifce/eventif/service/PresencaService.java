package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.ListaPresenca;
import br.edu.ifce.eventif.dto.ListaPresenca.Linha;
import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PresencaService {
    private final EventoService eventos;
    private final InscricaoRepository inscricoes;

    public PresencaService(EventoService eventos, InscricaoRepository inscricoes) {
        this.eventos = eventos;
        this.inscricoes = inscricoes;
    }

    @Transactional(readOnly = true)
    public ListaPresenca listar(Long eventoId, Long atividadeId, String email) {
        Atividade atividade = eventos.atividadeDoOrganizador(eventoId, atividadeId, email);
        List<Linha> linhas = inscricoes.findByAtividadeIdOrderByStatusAscUsuarioNomeAscIdAsc(atividadeId).stream()
                .map(inscricao -> new Linha(inscricao.getId(), inscricao.getUsuario().getNome(),
                        inscricao.getUsuario().getEmail(), inscricao.confirmada(), inscricao.isPresente()))
                .toList();
        return new ListaPresenca(atividade.getEvento().getTitulo(), atividade.getTitulo(), linhas);
    }

    @Transactional
    public void registrar(Long eventoId, Long atividadeId, String email, Set<Long> presentes) {
        eventos.bloquearAtividadeDoOrganizador(eventoId, atividadeId, email);
        List<Inscricao> confirmadas = inscricoes.findByAtividadeIdAndStatus(atividadeId, StatusInscricao.CONFIRMADA);
        Set<Long> ids = confirmadas.stream().map(Inscricao::getId).collect(Collectors.toSet());
        if (!ids.containsAll(presentes)) {
            throw new RegraInscricaoException("Selecione apenas pessoas com inscrição confirmada nessa atividade.");
        }
        confirmadas.forEach(inscricao -> inscricao.registrarPresenca(presentes.contains(inscricao.getId())));
    }
}
