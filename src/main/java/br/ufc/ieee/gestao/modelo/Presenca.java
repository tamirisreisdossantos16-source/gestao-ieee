package br.ufc.ieee.gestao.modelo;

import java.io.Serializable;

public class Presenca implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long idReuniao;
    private final String matriculaMembro;
    private SituacaoPresenca situacao;

    public Presenca(long idReuniao, String matriculaMembro, SituacaoPresenca situacao) {
        if (idReuniao <= 0 || matriculaMembro == null || matriculaMembro.isBlank() || situacao == null) {
            throw new IllegalArgumentException("Presenca invalida.");
        }
        this.idReuniao = idReuniao;
        this.matriculaMembro = matriculaMembro;
        this.situacao = situacao;
    }

    public boolean contaComoFalta() {
        return situacao == SituacaoPresenca.FALTA;
    }

    public long getIdReuniao() { return idReuniao; }
    public String getMatriculaMembro() { return matriculaMembro; }
    public SituacaoPresenca getSituacao() { return situacao; }
    public void setSituacao(SituacaoPresenca situacao) {
        if (situacao == null) throw new IllegalArgumentException("Situacao obrigatoria.");
        this.situacao = situacao;
    }
}
