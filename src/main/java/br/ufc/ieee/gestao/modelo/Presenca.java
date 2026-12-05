package br.ufc.ieee.gestao.modelo;

import java.io.Serializable;

public class Presenca implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long idReuniao;
    private final String matriculaMembro;
    private String situacao;

    public Presenca(long idReuniao, String matriculaMembro, String situacao) {
        if (idReuniao <= 0 || matriculaMembro == null || matriculaMembro.isBlank() || !SituacaoPresenca.valida(situacao)) {
            throw new IllegalArgumentException("Presenca invalida.");
        }
        this.idReuniao = idReuniao;
        this.matriculaMembro = matriculaMembro;
        this.situacao = situacao;
    }

    public boolean contaComoFalta() {
        return SituacaoPresenca.FALTA.equals(situacao);
    }

    public long getIdReuniao() { return idReuniao; }
    public String getMatriculaMembro() { return matriculaMembro; }
    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) {
        if (!SituacaoPresenca.valida(situacao)) throw new IllegalArgumentException("Situacao invalida.");
        this.situacao = situacao;
    }
}
