package br.ufc.ieee.gestao.modelo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Superclasse abstrata de todo membro do Ramo. Quem define o cargo são as
 * subclasses (Assessor, Coordenador, Presidente).
 *
 * A matrícula é a identidade da pessoa: nunca muda, mesmo quando o cargo muda.
 * Por isso o resto do sistema (login, demandas, comitês) guarda a MATRÍCULA,
 * e não o objeto Membro.
 */
public abstract class Membro implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String matricula;
    private final LocalDate dataIngresso;
    private String nome;
    private String email;
    private String curso;

    protected Membro(String nome, String matricula, String email, String curso, LocalDate dataIngresso) {
        if (emBranco(nome) || emBranco(matricula) || dataIngresso == null) {
            throw new IllegalArgumentException("Nome, matrícula e data de ingresso são obrigatórios.");
        }
        this.nome = nome.trim();
        this.matricula = matricula.trim();
        this.email = email == null ? "" : email.trim();
        this.curso = curso == null ? "" : curso.trim();
        this.dataIngresso = dataIngresso;
    }

    /** Construtor de cópia: usado na promoção/rebaixamento (mesmos dados, cargo novo). */
    protected Membro(Membro outro) {
        this(outro.nome, outro.matricula, outro.email, outro.curso, outro.dataIngresso);
    }

    /** Nome do cargo, para exibir nas telas e relatórios. */
    public abstract String getCargo();

    /** Pode cadastrar/desligar membros, mudar cargos e criar comitês? (RN03, RN08) */
    public abstract boolean podeAdministrar();

    /** Devolve um NOVO objeto com o cargo imediatamente acima. */
    public abstract Membro promovido();

    /** Devolve um NOVO objeto com o cargo imediatamente abaixo. */
    public abstract Membro rebaixado();

    public void atualizarDados(String nome, String email, String curso) {
        if (emBranco(nome)) throw new IllegalArgumentException("O nome é obrigatório.");
        this.nome = nome.trim();
        this.email = email == null ? "" : email.trim();
        this.curso = curso == null ? "" : curso.trim();
    }

    public String getMatricula() { return matricula; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getCurso() { return curso; }
    public LocalDate getDataIngresso() { return dataIngresso; }

    @Override
    public String toString() {
        return nome + " (" + matricula + ") - " + getCargo();
    }

    private static boolean emBranco(String s) {
        return s == null || s.isBlank();
    }
}
