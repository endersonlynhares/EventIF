package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DadosIniciais implements ApplicationRunner {
    private final UsuarioRepository usuarios;
    private final PerfilRepository perfis;
    private final CategoriaRepository categorias;
    private final EventoRepository eventos;
    private final AtividadeRepository atividades;
    private final PasswordEncoder senhas;
    private final Clock relogio;
    private final boolean demonstracao;
    private final String emailAdmin;
    private final String senhaAdmin;

    DadosIniciais(UsuarioRepository usuarios, PerfilRepository perfis, CategoriaRepository categorias,
                 EventoRepository eventos, AtividadeRepository atividades, PasswordEncoder senhas, Clock relogio,
                 @Value("${eventif.demo-enabled}") boolean demonstracao,
                 @Value("${eventif.admin-email}") String emailAdmin,
                 @Value("${eventif.admin-password}") String senhaAdmin) {
        this.usuarios = usuarios;
        this.perfis = perfis;
        this.categorias = categorias;
        this.eventos = eventos;
        this.atividades = atividades;
        this.senhas = senhas;
        this.relogio = relogio;
        this.demonstracao = demonstracao;
        this.emailAdmin = emailAdmin.strip().toLowerCase(Locale.ROOT);
        this.senhaAdmin = senhaAdmin;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Perfil perfilAdmin = perfis.findForUpdateByNome(Perfil.ADMIN).orElseThrow();
        criarAdmin(perfilAdmin);
        if (!demonstracao) {
            return;
        }

        criarContaDemonstracao("Participante de Demonstração", "participante@eventif.local", "Participante123!",
                Perfil.PARTICIPANTE);
        criarContaDemonstracao("Organização de Demonstração", "organizador@eventif.local", "Organizador123!",
                Perfil.ORGANIZADOR)
                .ifPresent(this::criarEventos);
    }

    private void criarAdmin(Perfil perfilAdmin) {
        var administrador = usuarios.findWithPerfisByEmail(emailAdmin);
        if (administrador.isPresent()) {
            if (!administrador.get().temPerfil(Perfil.ADMIN)) {
                throw new IllegalStateException("EVENTIF_ADMIN_EMAIL já pertence a uma conta sem o perfil ADMIN.");
            }
            return;
        }

        String senha = demonstracao && senhaAdmin.isEmpty() ? "AdminEventif123!" : senhaAdmin;
        int tamanho = senha.getBytes(StandardCharsets.UTF_8).length;
        if (senha.isBlank() || tamanho < 8 || tamanho > 72) {
            throw new IllegalStateException("Configure EVENTIF_ADMIN_PASSWORD com 8 a 72 bytes.");
        }
        if (emailAdmin.isBlank()) {
            throw new IllegalStateException("Configure EVENTIF_ADMIN_EMAIL com o e-mail do administrador.");
        }
        usuarios.save(new Usuario("Administração EventIF", emailAdmin, senhas.encode(senha), perfilAdmin));
    }

    private Optional<Usuario> criarContaDemonstracao(String nome, String email, String senha, String nomePerfil) {
        if (usuarios.existsByEmail(email)) {
            return Optional.empty();
        }
        Perfil perfil = perfis.findByNome(nomePerfil).orElseThrow();
        return Optional.of(usuarios.save(new Usuario(nome, email, senhas.encode(senha), perfil)));
    }

    private void criarEventos(Usuario organizador) {
        LocalDate hoje = LocalDate.now(relogio);
        Evento tecnologia = criarEvento(
                "Tecnologia", "Semana de Computação",
                "Encontro para discutir práticas de desenvolvimento e aprender com atividades de programação.",
                "IFCE Campus Fortaleza · Auditório Central", hoje.plusDays(2), organizador);
        criarAtividade(tecnologia, "Introdução à programação concorrente", TipoAtividade.PALESTRA,
                "Lívia Nascimento", 9, 2, 40);
        criarAtividade(tecnologia, "Oficina de Git e GitHub", TipoAtividade.OFICINA,
                "Rafael Oliveira", 10, 2, 1);

        Evento extensao = criarEvento(
                "Extensão", "Jornada de Extensão",
                "Atividades sobre educação, projetos comunitários e inclusão digital.",
                "IFCE Campus Fortaleza · Bloco Didático", hoje.plusDays(10), organizador);
        criarAtividade(extensao, "Projetos de extensão com a comunidade", TipoAtividade.PALESTRA,
                "Camila Souza", 14, 2, 25);
        criarAtividade(extensao, "Inclusão digital na prática", TipoAtividade.MINICURSO,
                "Daniel Lima", 16, 2, 15);
    }

    private Evento criarEvento(String nomeCategoria, String titulo, String descricao, String local, LocalDate data,
                               Usuario organizador) {
        Categoria categoria = categorias.findByNomeIgnoreCase(nomeCategoria)
                .orElseGet(() -> categorias.save(new Categoria(nomeCategoria)));
        Evento evento = new Evento(organizador, categoria, titulo, descricao, local, data, data);
        evento.alterarStatus(StatusEvento.PUBLICADO);
        return eventos.save(evento);
    }

    private void criarAtividade(Evento evento, String titulo, TipoAtividade tipo, String ministrante,
                                int hora, int cargaHoraria, int vagas) {
        var inicio = evento.getDataInicio().atTime(hora, 0);
        atividades.save(new Atividade(evento, titulo, tipo, ministrante,
                inicio, inicio.plusHours(cargaHoraria), cargaHoraria, vagas));
    }
}
