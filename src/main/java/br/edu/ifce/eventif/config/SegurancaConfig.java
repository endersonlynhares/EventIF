package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.Perfil;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;
import org.springframework.web.util.UriComponentsBuilder;

@Configuration
class SegurancaConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessoes,
                                            SessionFlashMapManager flashMapManager) throws Exception {
        var entrou = new SavedRequestAwareAuthenticationSuccessHandler();
        entrou.setRedirectStrategy(redirecionarComFlash(flashMapManager, "sucesso", "Você entrou na sua conta."));
        var falhou = new SimpleUrlAuthenticationFailureHandler("/login?error=1");
        falhou.setRedirectStrategy(redirecionarComFlash(flashMapManager, "erro", "E-mail ou senha inválidos."));
        var saiu = new SimpleUrlLogoutSuccessHandler();
        saiu.setDefaultTargetUrl("/login?saiu=1");
        saiu.setRedirectStrategy(redirecionarComFlash(flashMapManager, "sucesso", "Você saiu da sua conta."));

        return http.authorizeHttpRequests(rotas -> rotas
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                        .requestMatchers("/", "/eventos/**", "/login", "/cadastro", "/css/**",
                                "/img/marca/**", "/fonts/*.woff2", "/favicon.ico")
                        .permitAll()
                        .requestMatchers("/organizador/**").hasAuthority(Perfil.ORGANIZADOR)
                        .requestMatchers("/admin/**").hasAuthority(Perfil.ADMIN)
                        .requestMatchers("/inscricoes/**", "/certificados/**").hasAuthority(Perfil.PARTICIPANTE)
                        .anyRequest().authenticated())
                .formLogin(formulario -> formulario.loginPage("/login").usernameParameter("email")
                        .passwordParameter("senha")
                        .successHandler(entrou).failureHandler(falhou).permitAll())
                .logout(logout -> logout.logoutSuccessHandler(saiu))
                .sessionManagement(sessao -> sessao.maximumSessions(-1).sessionRegistry(sessoes)
                        .expiredUrl("/login?perfilAlterado"))
                .build();
    }

    private RedirectStrategy redirecionarComFlash(SessionFlashMapManager flashMapManager, String chave, String texto) {
        var redirecionamento = new DefaultRedirectStrategy();
        return (request, response, destino) -> {
            var uri = UriComponentsBuilder.fromUriString(destino).build();
            var flash = new FlashMap();
            flash.put(chave, texto);
            flash.setTargetRequestPath(uri.getHost() == null ? request.getContextPath() + uri.getPath() : uri.getPath());
            flash.addTargetRequestParams(uri.getQueryParams());
            flashMapManager.saveOutputFlashMap(flash, request, response);
            redirecionamento.sendRedirect(request, response, destino);
        };
    }

    @Bean
    SessionFlashMapManager flashMapManager() {
        return new SessionFlashMapManager();
    }

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
