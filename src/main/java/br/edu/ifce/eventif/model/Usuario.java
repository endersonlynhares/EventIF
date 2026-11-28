package br.edu.ifce.eventif.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 60)
    private String senha;

    @Column(nullable = false)
    private boolean ativo;

    @ManyToMany
    @JoinTable(name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id"))
    private Set<Perfil> perfis = new HashSet<>();

    protected Usuario() {}

    public Usuario(String nome, String email, String senha, Perfil perfil) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        ativo = true;
        perfis.add(perfil);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public String getAutoridade() {
        if (temPerfil(Perfil.ADMIN)) {
            return Perfil.ADMIN;
        }
        if (temPerfil(Perfil.ORGANIZADOR)) {
            return Perfil.ORGANIZADOR;
        }
        return temPerfil(Perfil.PARTICIPANTE) ? Perfil.PARTICIPANTE : null;
    }

    public String senhaCodificada() {
        return senha;
    }

    public boolean temPerfil(String perfil) {
        return perfis.stream().anyMatch(item -> item.getNome().equals(perfil));
    }

    public void alterarPerfil(Perfil perfil, boolean conceder) {
        if (conceder) {
            perfis.add(perfil);
        } else {
            perfis.remove(perfil);
        }
    }
}
