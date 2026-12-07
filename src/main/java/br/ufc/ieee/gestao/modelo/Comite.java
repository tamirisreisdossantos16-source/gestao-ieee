package br.ufc.ieee.gestao.modelo;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Comitê do Ramo. Guarda apenas MATRÍCULAS dos membros (e do coordenador),
 * então promover ou rebaixar alguém não quebra nada aqui.
 *
 * Regra interna do próprio modelo: o coordenador sempre é membro do comitê.
 * As regras de permissão (quem pode fazer o quê) ficam em SistemaIEEE.
 */
public class Comite implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String nome;
    private String matriculaCoordenador;
    private final Set<String> matriculasMembros = new LinkedHashSet<>();

    public Comite(String id, String nome, String matriculaCoordenador) {
        if (emBranco(id) || emBranco(nome) || emBranco(matriculaCoordenador)) {
            throw new IllegalArgumentException("Id, nome e coordenador do comitê são obrigatórios.");
        }
        this.id = id.trim();
        this.nome = nome.trim();
        this.matriculaCoordenador = matriculaCoordenador.trim();
        this.matriculasMembros.add(this.matriculaCoordenador);
    }

    public void renomear(String novoNome) {
        if (emBranco(novoNome)) throw new IllegalArgumentException("O nome do comitê é obrigatório.");
        this.nome = novoNome.trim();
    }

    public void trocarCoordenador(String novaMatricula) {
        if (emBranco(novaMatricula)) throw new IllegalArgumentException("Coordenador inválido.");
        matriculasMembros.add(novaMatricula.trim()); // o coordenador sempre é membro
        this.matriculaCoordenador = novaMatricula.trim();
    }

    public void adicionarMembro(String matricula) {
        if (emBranco(matricula)) throw new IllegalArgumentException("Matrícula inválida.");
        matriculasMembros.add(matricula.trim());
    }

    public void removerMembro(String matricula) {
        if (matricula != null && matricula.equals(matriculaCoordenador)) {
            throw new IllegalStateException("O coordenador não pode ser removido: defina outro antes.");
        }
        matriculasMembros.remove(matricula);
    }

    public boolean temMembro(String matricula) { return matriculasMembros.contains(matricula); }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getMatriculaCoordenador() { return matriculaCoordenador; }
    public Set<String> getMatriculasMembros() { return Collections.unmodifiableSet(matriculasMembros); }

    @Override
    public String toString() { return nome + " [" + id + "]"; }

    private static boolean emBranco(String s) { return s == null || s.isBlank(); }
}
