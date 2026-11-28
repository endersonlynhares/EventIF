package br.edu.ifce.eventif.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(name = "inscricao", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "atividade_id"}))
public class Inscricao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private boolean presente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusInscricao status;

    protected Inscricao() {}

    public Inscricao(Usuario usuario, Atividade atividade, LocalDateTime dataHora, StatusInscricao status) {
        this.usuario = usuario;
        this.atividade = atividade;
        this.dataHora = dataHora;
        this.status = status;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Atividade getAtividade() { return atividade; }
    public LocalDateTime getDataHora() { return dataHora; }
    public boolean isPresente() { return presente; }
    public StatusInscricao getStatus() { return status; }

    public boolean confirmada() {
        return status == StatusInscricao.CONFIRMADA;
    }

    public void confirmar() {
        status = StatusInscricao.CONFIRMADA;
    }

    public void registrarPresenca(boolean presente) {
        this.presente = presente;
    }
}
