package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadesDoEvento;
import br.edu.ifce.eventif.dto.EventoForm;
import br.edu.ifce.eventif.exception.RegraEventoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EventoService {

    private final EventoRepository eventos;
    private final AtividadeRepository atividades;
    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;

    EventoService(EventoRepository eventos, AtividadeRepository atividades,
                   UsuarioRepository usuarios, CategoriaRepository categorias) {
        this.eventos = eventos;
        this.atividades = atividades;
        this.usuarios = usuarios;
        this.categorias = categorias;
    }

    public List<Evento> eventosDoOrganizador(String email) {
        return eventos.findByOrganizadorEmailOrderByDataInicioDescIdDesc(email);
    }

    public Evento eventoDoOrganizador(Long eventoId, String email) {
        return exigirDono(eventos.findOneById(eventoId), email);
    }

    public Atividade atividadeDoOrganizador(Long eventoId, Long atividadeId, String email) {
        eventoDoOrganizador(eventoId, email);
        return exigirAtividade(atividades.findByIdAndEventoId(atividadeId, eventoId), atividadeId);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Evento bloquearEventoDoOrganizador(Long eventoId, String email) {
        return exigirDono(eventos.findByIdForShare(eventoId), email);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Atividade bloquearAtividadeDoOrganizador(Long eventoId, Long atividadeId, String email) {
        bloquearEventoDoOrganizador(eventoId, email);
        return exigirAtividade(atividades.findDoEventoForUpdate(atividadeId, eventoId), atividadeId);
    }

    public AtividadesDoEvento listarAtividades(Long eventoId, String email) {
        Evento evento = eventoDoOrganizador(eventoId, email);
        return new AtividadesDoEvento(evento, atividades.findByEventoIdOrderByInicioAscIdAsc(eventoId));
    }

    @Transactional
    public void criar(EventoForm formulario, String email) {
        validarDatas(formulario);
        Usuario organizador = usuarios.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Organizador não encontrado."));
        eventos.save(new Evento(organizador, categoria(formulario), formulario.titulo(), formulario.descricao(),
                formulario.local(), formulario.dataInicio(), formulario.dataFim()));
    }

    @Transactional
    public void atualizar(Long id, EventoForm formulario, String email) {
        Evento evento = exigirDono(eventos.findByIdForUpdate(id), email);
        validarDatas(formulario);
        if (formulario.dataInicio().isAfter(evento.getDataInicio())
                && atividades.existsByEventoIdAndInicioLessThan(id, formulario.dataInicio().atStartOfDay())) {
            throw new RegraEventoException("dataInicio", "A data inicial precisa incluir todas as atividades.");
        }
        if (formulario.dataFim().isBefore(evento.getDataFim())
                && atividades.existsByEventoIdAndFimGreaterThanEqual(id, formulario.dataFim().plusDays(1).atStartOfDay())) {
            throw new RegraEventoException("dataFim", "A data final precisa incluir todas as atividades.");
        }
        evento.atualizar(categoria(formulario), formulario.titulo(), formulario.descricao(),
                formulario.local(), formulario.dataInicio(), formulario.dataFim());
    }

    @Transactional
    public void publicar(Long id, String email) {
        Evento evento = exigirDono(eventos.findByIdForUpdate(id), email);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraEventoException("Apenas eventos em rascunho podem ser publicados.");
        }
        evento.alterarStatus(StatusEvento.PUBLICADO);
    }

    @Transactional
    public void encerrar(Long id, String email) {
        Evento evento = exigirDono(eventos.findByIdForUpdate(id), email);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraEventoException("Apenas eventos publicados podem ser encerrados.");
        }
        evento.alterarStatus(StatusEvento.ENCERRADO);
    }

    @Transactional
    public void excluir(Long id, String email) {
        eventos.delete(exigirDono(eventos.findByIdForUpdate(id), email));
    }

    private Evento exigirDono(Optional<Evento> encontrado, String email) {
        Evento evento = encontrado.orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
        if (!evento.getOrganizador().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Este evento pertence a outro organizador.");
        }
        return evento;
    }

    private Atividade exigirAtividade(Optional<Atividade> encontrada, Long atividadeId) {
        if (encontrada.isEmpty() && atividades.existsById(atividadeId)) {
            throw new AccessDeniedException("Esta atividade pertence a outro evento.");
        }
        return encontrada.orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
    }

    private Categoria categoria(EventoForm formulario) {
        return categorias.findById(formulario.categoriaId())
                .orElseThrow(() -> new RegraEventoException("categoriaId", "Selecione uma categoria existente."));
    }

    private void validarDatas(EventoForm formulario) {
        LocalDate inicio = formulario.dataInicio();
        if (formulario.dataFim().isBefore(inicio)) {
            throw new RegraEventoException("dataFim", "A data final deve ser igual ou posterior à data inicial.");
        }
    }
}
