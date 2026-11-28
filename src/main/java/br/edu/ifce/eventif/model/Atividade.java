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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Atividade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @Enumerated(EnumType.STRING)
    private TipoAtividade tipo;

    private String ministrante;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private int cargaHoraria;
    private int vagas;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Evento evento;

    @OneToMany(mappedBy = "atividade")
    private List<Inscricao> inscricoes = new ArrayList<>();

    protected Atividade() {
    }

    public Atividade(Evento evento, String titulo, TipoAtividade tipo, String ministrante,
                     LocalDateTime inicio, LocalDateTime fim, int cargaHoraria, int vagas) {
        this.evento = evento;
        atualizar(titulo, tipo, ministrante, inicio, fim, cargaHoraria, vagas);
    }

    public void atualizar(String titulo, TipoAtividade tipo, String ministrante,
                          LocalDateTime inicio, LocalDateTime fim, int cargaHoraria, int vagas) {
        this.titulo = titulo.strip();
        this.tipo = tipo;
        this.ministrante = ministrante.strip();
        this.inicio = inicio;
        this.fim = fim;
        this.cargaHoraria = cargaHoraria;
        this.vagas = vagas;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public TipoAtividade getTipo() {
        return tipo;
    }

    public String getMinistrante() {
        return ministrante;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public int getVagas() {
        return vagas;
    }

    public Evento getEvento() {
        return evento;
    }
}
