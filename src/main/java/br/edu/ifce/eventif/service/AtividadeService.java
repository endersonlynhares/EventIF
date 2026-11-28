package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadeForm;
import br.edu.ifce.eventif.exception.RegraEventoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtividadeService {

    private final EventoService eventos;
    private final AtividadeRepository atividades;
    private final InscricaoRepository inscricoes;
    private final InscricaoService fila;
    private final UsuarioRepository usuarios;

    AtividadeService(EventoService eventos, AtividadeRepository atividades, InscricaoRepository inscricoes,
                     InscricaoService fila, UsuarioRepository usuarios) {
        this.eventos = eventos;
        this.atividades = atividades;
        this.inscricoes = inscricoes;
        this.fila = fila;
        this.usuarios = usuarios;
    }

    @Transactional
    public void criar(Long eventoId, AtividadeForm formulario, String email) {
        Evento evento = eventos.bloquearEventoDoOrganizador(eventoId, email);
        validarPeriodo(evento, formulario);
        atividades.save(new Atividade(evento, formulario.titulo(), formulario.tipo(), formulario.ministrante(),
                formulario.inicio(), formulario.fim(), formulario.cargaHoraria(), formulario.vagas()));
    }

    @Transactional
    public void atualizar(Long eventoId, Long id, AtividadeForm formulario, String email) {
        Atividade atividade = eventos.bloquearAtividadeDoOrganizador(eventoId, id, email);
        validarPeriodo(atividade.getEvento(), formulario);
        validarAlteracao(atividade, formulario);
        boolean ampliouVagas = formulario.vagas() > atividade.getVagas();
        atividade.atualizar(formulario.titulo(), formulario.tipo(), formulario.ministrante(),
                formulario.inicio(), formulario.fim(), formulario.cargaHoraria(), formulario.vagas());
        if (ampliouVagas) {
            fila.preencherVagas(atividade);
        }
    }

    @Transactional
    public void excluir(Long eventoId, Long id, String email) {
        atividades.delete(eventos.bloquearAtividadeDoOrganizador(eventoId, id, email));
    }

    private void validarPeriodo(Evento evento, AtividadeForm formulario) {
        if (formulario.inicio().toLocalDate().isBefore(evento.getDataInicio())) {
            throw new RegraEventoException("inicio", "A atividade deve começar dentro do período do evento.");
        }
        if (!formulario.fim().isAfter(formulario.inicio())) {
            throw new RegraEventoException("fim", "O fim da atividade deve ser posterior ao início.");
        }
        if (formulario.fim().toLocalDate().isAfter(evento.getDataFim())) {
            throw new RegraEventoException("fim", "A atividade deve terminar dentro do período do evento.");
        }
    }

    private void validarAlteracao(Atividade atividade, AtividadeForm formulario) {
        boolean mudouHorario = !atividade.getInicio().equals(formulario.inicio())
                || !atividade.getFim().equals(formulario.fim());
        Long id = atividade.getId();
        if (mudouHorario && !usuarios.bloquearInscritos(id).isEmpty()
                && inscricoes.buscarSobreposicaoDosInscritos(
                        atividade, formulario.inicio(), formulario.fim(), Limit.of(1)).isPresent()) {
            throw new RegraEventoException("inicio", "O novo horário conflita com outra atividade de quem já se inscreveu.");
        }
        if (formulario.vagas() < atividade.getVagas()
                && inscricoes.countByAtividadeIdAndStatus(id, StatusInscricao.CONFIRMADA) > formulario.vagas()) {
            throw new RegraEventoException("vagas", "O limite deve acomodar todas as inscrições confirmadas.");
        }
    }
}
