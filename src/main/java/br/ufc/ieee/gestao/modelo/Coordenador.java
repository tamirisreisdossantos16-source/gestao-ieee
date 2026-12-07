package br.ufc.ieee.gestao.modelo;

import java.time.LocalDate;

public class Coordenador extends Membro {
    private static final long serialVersionUID = 1L;

    public Coordenador(String nome, String matricula, String email, String curso, LocalDate dataIngresso) {
        super(nome, matricula, email, curso, dataIngresso);
    }

    /** Cria o cargo a partir de outro membro, preservando todos os dados. */
    public Coordenador(Membro outro) {
        super(outro);
    }

    @Override
    public String getCargo() { return "Coordenador"; }

    @Override
    public boolean podeAdministrar() { return false; }

    @Override
    public Membro promovido() { return new Presidente(this); }

    @Override
    public Membro rebaixado() { return new Assessor(this); }
}
