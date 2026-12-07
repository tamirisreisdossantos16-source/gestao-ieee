package br.ufc.ieee.gestao.modelo;

import java.time.LocalDate;

public class Presidente extends Membro {
    private static final long serialVersionUID = 1L;

    public Presidente(String nome, String matricula, String email, String curso, LocalDate dataIngresso) {
        super(nome, matricula, email, curso, dataIngresso);
    }

    /** Cria o cargo a partir de outro membro, preservando todos os dados. */
    public Presidente(Membro outro) {
        super(outro);
    }

    @Override
    public String getCargo() { return "Presidente"; }

    @Override
    public boolean podeAdministrar() { return true; }

    @Override
    public Membro promovido() { throw new IllegalStateException("Já está no cargo máximo."); }

    @Override
    public Membro rebaixado() { return new Coordenador(this); }
}
