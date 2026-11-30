package br.edu.ifce.eventif.service;

import static br.edu.ifce.eventif.model.StatusInscricao.CONFIRMADA;
import static br.edu.ifce.eventif.model.StatusInscricao.LISTA_ESPERA;

import br.edu.ifce.eventif.dto.MinhasInscricoes;
import br.edu.ifce.eventif.dto.MinhasInscricoes.CertificadoDisponivel;
import br.edu.ifce.eventif.dto.MinhasInscricoes.Linha;
import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.repository.projection.VinculoInscricao;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InscricaoService {
    private final InscricaoRepository inscricoes;
    private final AtividadeRepository atividades;
    private final EventoRepository eventos;
    private final UsuarioRepository usuarios;
    private final Clock clock;

    public InscricaoService(InscricaoRepository inscricoes, AtividadeRepository atividades,
            EventoRepository eventos, UsuarioRepository usuarios, Clock clock) {
        this.inscricoes = inscricoes;
        this.atividades = atividades;
        this.eventos = eventos;
        this.usuarios = usuarios;
        this.clock = clock;
    }

    @Transactional
    public StatusInscricao inscrever(Long atividadeId, String email) {
        Long eventoId = atividades.findEventoIdById(atividadeId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
        Evento evento = bloquearEvento(eventoId);
        Atividade atividade = bloquearAtividade(atividadeId);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraInscricaoException("As inscrições só estão abertas para eventos publicados.");
        }

        Usuario usuario = usuarios.findByEmailForUpdate(email)
                .orElseThrow(() -> new AccessDeniedException("Conta não encontrada."));
        if (inscricoes.existsByUsuarioAndAtividade(usuario, atividade)) {
            throw new RegraInscricaoException("Você já solicitou inscrição nesta atividade.");
        }
        if (inscricoes.existsByUsuarioAndAtividadeInicioBeforeAndAtividadeFimAfter(
                usuario, atividade.getFim(), atividade.getInicio())) {
            throw new RegraInscricaoException("Você já tem uma inscrição ou lista de espera nesse horário.");
        }

        StatusInscricao status = inscricoes.countByAtividadeIdAndStatus(atividadeId, CONFIRMADA) < atividade.getVagas()
                ? CONFIRMADA : LISTA_ESPERA;
        inscricoes.save(new Inscricao(usuario, atividade, LocalDateTime.now(clock), status));
        return status;
    }

    @Transactional
    public void cancelar(Long inscricaoId, String email) {
        VinculoInscricao vinculo = inscricoes.findVinculoDaInscricao(inscricaoId, email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada."));
        Evento evento = bloquearEvento(vinculo.getEventoId());
        Atividade atividade = bloquearAtividade(vinculo.getAtividadeId());
        Inscricao inscricao = inscricoes.findByIdAndUsuarioEmail(inscricaoId, email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada."));
        if (!LocalDateTime.now(clock).isBefore(atividade.getInicio())) {
            throw new RegraInscricaoException("O cancelamento só é permitido antes do início da atividade.");
        }

        inscricoes.delete(inscricao);
        if (inscricao.confirmada() && evento.getStatus() == StatusEvento.PUBLICADO) {
            promover(atividade.getId(), 1);
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void preencherVagas(Atividade atividade) {
        if (atividade.getEvento().getStatus() == StatusEvento.PUBLICADO) {
            long confirmadas = inscricoes.countByAtividadeIdAndStatus(atividade.getId(), CONFIRMADA);
            int vagasLivres = atividade.getVagas() - Math.toIntExact(confirmadas);
            if (vagasLivres > 0) {
                promover(atividade.getId(), vagasLivres);
            }
        }
    }

    @Transactional(readOnly = true)
    public MinhasInscricoes listar(String email) {
        List<Inscricao> registros = inscricoes.findByUsuarioEmailOrderByAtividadeInicioAscIdAsc(email);
        LocalDateTime agora = LocalDateTime.now(clock);
        List<Linha> linhas = registros.stream()
                .map(inscricao -> {
                    Atividade atividade = inscricao.getAtividade();
                    Evento evento = atividade.getEvento();
                    return new Linha(inscricao.getId(), evento.getId(), evento.getTitulo(), evento.getStatus(),
                            atividade.getTitulo(), atividade.getInicio(), inscricao.confirmada(), inscricao.isPresente(),
                            agora.isBefore(atividade.getInicio()));
                })
                .toList();
        List<CertificadoDisponivel> certificados = linhas.stream()
                .filter(linha -> linha.presente() && linha.statusEvento() == StatusEvento.ENCERRADO)
                .map(linha -> new CertificadoDisponivel(linha.eventoId(), linha.evento()))
                .distinct()
                .toList();
        return new MinhasInscricoes(linhas, certificados);
    }

    private Atividade bloquearAtividade(Long id) {
        return atividades.findByIdForUpdate(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
    }

    private Evento bloquearEvento(Long id) {
        return eventos.findByIdForShare(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
    }

    private void promover(Long atividadeId, int vagasLivres) {
        inscricoes.findByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(atividadeId, LISTA_ESPERA, Limit.of(vagasLivres))
                .forEach(Inscricao::confirmar);
    }
}
