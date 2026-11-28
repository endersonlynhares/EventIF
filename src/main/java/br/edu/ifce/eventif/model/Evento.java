package br.edu.ifce.eventif.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descricao;
    private String local;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    @Enumerated(EnumType.STRING)
    private StatusEvento status = StatusEvento.RASCUNHO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Usuario organizador;

    @OneToMany(mappedBy = "evento")
    private List<Atividade> atividades = new ArrayList<>();

    protected Evento() {
    }

    public Evento(Usuario organizador, Categoria categoria, String titulo, String descricao,
                  String local, LocalDate dataInicio, LocalDate dataFim) {
        this.organizador = organizador;
        atualizar(categoria, titulo, descricao, local, dataInicio, dataFim);
    }

    public void atualizar(Categoria categoria, String titulo, String descricao,
                          String local, LocalDate dataInicio, LocalDate dataFim) {
        this.categoria = categoria;
        this.titulo = titulo.strip();
        this.descricao = descricao.strip();
        this.local = local.strip();
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public void alterarStatus(StatusEvento status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getLocal() {
        return local;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public StatusEvento getStatus() {
        return status;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Usuario getOrganizador() {
        return organizador;
    }
}
