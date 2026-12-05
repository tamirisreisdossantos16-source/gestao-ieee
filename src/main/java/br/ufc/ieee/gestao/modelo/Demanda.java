package br.ufc.ieee.gestao.modelo;

import java.time.LocalDate;
import java.io.Serializable;

/** Representa uma demanda atribuida a um membro de um comite. */
public class Demanda implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private final String idComite;
    private final String matriculaResponsavel;
    private final String titulo;
    private final String descricao;
    private final LocalDate prazo;
    private final LocalDate dataCriacao;
    private LocalDate dataConclusao;
    private String status;
    private String feedback;

    public Demanda(long id, String idComite, String matriculaResponsavel,
                   String titulo, String descricao, LocalDate prazo) {
        this(id, idComite, matriculaResponsavel, titulo, descricao, prazo, LocalDate.now());
    }

    // Fazer depois (Tamiris): salvar e recuperar estas datas junto com a demanda.
    public Demanda(long id, String idComite, String matriculaResponsavel,
                   String titulo, String descricao, LocalDate prazo, LocalDate dataCriacao) {
        if (id <= 0 || emBranco(idComite) || emBranco(matriculaResponsavel)
                || emBranco(titulo) || prazo == null || dataCriacao == null) {
            throw new IllegalArgumentException("Dados obrigatorios da demanda nao informados.");
        }
        this.id = id;
        this.idComite = idComite;
        this.matriculaResponsavel = matriculaResponsavel;
        this.titulo = titulo;
        this.descricao = descricao == null ? "" : descricao;
        this.prazo = prazo;
        this.dataCriacao = dataCriacao;
        this.status = StatusDemanda.PENDENTE;
    }

    public void atualizarAndamento() {
        if (StatusDemanda.CONCLUIDA.equals(status)) {
            throw new IllegalStateException("Demanda concluida nao pode ser alterada.");
        }
        status = StatusDemanda.EM_ANDAMENTO;
    }

    public void registrarEntrega() {
        if (StatusDemanda.CONCLUIDA.equals(status)) {
            throw new IllegalStateException("Demanda concluida nao pode receber nova entrega.");
        }
        status = StatusDemanda.ENTREGUE;
    }

    public void concluir(String feedback) {
        concluir(feedback, LocalDate.now());
    }

    public void concluir(String feedback, LocalDate dataConclusao) {
        if (!StatusDemanda.ENTREGUE.equals(status)) {
            throw new IllegalStateException("A demanda precisa estar entregue antes de ser concluida.");
        }
        if (emBranco(feedback)) {
            throw new IllegalArgumentException("O feedback do coordenador e obrigatorio.");
        }
        if (dataConclusao == null || dataConclusao.isBefore(dataCriacao)) {
            throw new IllegalArgumentException("Data de conclusao invalida.");
        }
        this.feedback = feedback;
        this.dataConclusao = dataConclusao;
        this.status = StatusDemanda.CONCLUIDA;
    }

    public boolean estaAtrasada(LocalDate hoje) {
        return !dataCriacao.isAfter(hoje) && prazo.isBefore(hoje)
                && (dataConclusao == null || dataConclusao.isAfter(hoje));
    }

    public long getId() { return id; }
    public String getIdComite() { return idComite; }
    public String getMatriculaResponsavel() { return matriculaResponsavel; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public LocalDate getPrazo() { return prazo; }
    public LocalDate getDataCriacao() { return dataCriacao; }
    public LocalDate getDataConclusao() { return dataConclusao; }
    public String getStatus() { return status; }
    public String getFeedback() { return feedback; }

    private static boolean emBranco(String valor) {
        return valor == null || valor.isBlank();
    }
}
