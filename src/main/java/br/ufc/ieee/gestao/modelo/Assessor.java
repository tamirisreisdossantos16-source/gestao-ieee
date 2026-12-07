package br.ufc.ieee.gestao.modelo;

import java.time.LocalDate;

public class Assessor extends Membro {
    private static final long serialVersionUID = 1L;

    public Assessor(String nome, String matricula, String email, String curso, LocalDate dataIngresso) {
        super(nome, matricula, email, curso, dataIngresso);
    }

    /** Cria o cargo a partir de outro membro, preservando todos os dados. */
    public Assessor(Membro outro) {
        super(outro);
    }

    @Override
    public String getCargo() { return "Assessor"; }

    @Override
    public boolean podeAdministrar() { return false; }

    @Override
    public Membro promovido() { return new Coordenador(this); }

    @Override
    public Membro rebaixado() { throw new IllegalStateException("Já está no cargo mínimo."); }
}
