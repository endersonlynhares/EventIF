package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.exception.CadastroInvalidoException;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarios;
    private final PerfilRepository perfis;
    private final PasswordEncoder senhas;
    private final ApplicationEventPublisher eventos;
    private final SessionRegistry sessoes;

    public UsuarioService(UsuarioRepository usuarios, PerfilRepository perfis, PasswordEncoder senhas,
                          ApplicationEventPublisher eventos, SessionRegistry sessoes) {
        this.usuarios = usuarios;
        this.perfis = perfis;
        this.senhas = senhas;
        this.eventos = eventos;
        this.sessoes = sessoes;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = usuarios.findWithPerfisByEmail(normalizarEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
        String autoridade = usuario.getAutoridade();
        var permissoes = autoridade == null ? List.<SimpleGrantedAuthority>of()
                : List.of(new SimpleGrantedAuthority(autoridade));
        return User.withUsername(usuario.getEmail()).password(usuario.senhaCodificada())
                .disabled(!usuario.isAtivo() || autoridade == null).authorities(permissoes).build();
    }

    @Transactional
    public void cadastrar(String nome, String email, String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new CadastroInvalidoException("senha", "Use uma senha de até 72 bytes.");
        }

        Perfil participante = perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow();
        Usuario usuario = new Usuario(nome.strip(), normalizarEmail(email), senhas.encode(senha), participante);
        try {
            usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new CadastroInvalidoException("email", "Já existe uma conta com este e-mail.");
        }
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAllByOrderByNomeAscIdAsc();
    }

    @Transactional
    public void alterarOrganizador(Long id, boolean conceder) {
        Usuario usuario = usuarios.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        if (usuario.temPerfil(Perfil.ADMIN)) {
            throw new IllegalStateException("O perfil de um administrador não pode ser alterado aqui.");
        }
        if (usuario.temPerfil(Perfil.ORGANIZADOR) == conceder) {
            return;
        }

        usuario.alterarPerfil(perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow(), conceder);
        eventos.publishEvent(new PerfilAlterado(usuario.getEmail()));
    }

    @TransactionalEventListener
    public void encerrarSessoes(PerfilAlterado alteracao) {
        var principal = User.withUsername(alteracao.email()).password("").authorities(List.of()).build();
        sessoes.getAllSessions(principal, false).forEach(SessionInformation::expireNow);
    }

    private String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private record PerfilAlterado(String email) {}
}
