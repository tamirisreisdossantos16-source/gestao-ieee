package br.ufc.ieee.gestao.modelo;

public class Presenca {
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
    public void setSituacao(SituacaoPresenca situacao) { this.situacao = situacao; }
}
