package br.ufc.ieee.gestao.servico;

import br.ufc.ieee.gestao.modelo.Assessor;
import br.ufc.ieee.gestao.modelo.Comite;
import br.ufc.ieee.gestao.modelo.Coordenador;
import br.ufc.ieee.gestao.modelo.Membro;
import br.ufc.ieee.gestao.modelo.Presidente;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda os membros e comitês e aplica as regras de negócio (RN01, RN02, RN03, RN08).
 *
 * Todo método que muda algo recebe a MATRÍCULA de quem está pedindo ("autor") e
 * consulta o cargo ATUAL dele aqui dentro. Assim, se o autor foi promovido ou
 * rebaixado agora há pouco, a permissão já reflete isso, sem precisar fazer login de novo.
 *
 * Os métodos são synchronized porque, num site, várias pessoas podem acessar ao mesmo tempo.
 */
public class SistemaIEEE {
    private final Map<String, Membro> membros = new LinkedHashMap<>();
    private final Map<String, Comite> comites = new LinkedHashMap<>();

    // ---------------------------------------------------------------- membros

    /** Só funciona com o sistema vazio: cria o primeiro Presidente, que depois cadastra os demais. */
    public synchronized Membro cadastrarPresidenteInicial(String nome, String matricula, String email,
                                                          String curso, LocalDate dataIngresso) {
        if (!membros.isEmpty()) {
            throw new IllegalStateException("O Presidente inicial só pode ser criado com o sistema vazio.");
        }
        Membro presidente = new Presidente(nome, matricula, email, curso, dataIngresso);
        membros.put(presidente.getMatricula(), presidente);
        return presidente;
    }

    /** RN03: só o Presidente cadastra. RN01: matrícula única. O cargo é o da classe do objeto recebido. */
    public synchronized void cadastrarMembro(String matriculaAutor, Membro novo) {
        exigirAdministrador(matriculaAutor);
        if (novo == null) throw new IllegalArgumentException("Membro inválido.");
        if (membros.containsKey(novo.getMatricula())) {
            throw new IllegalArgumentException("Já existe um membro com a matrícula " + novo.getMatricula() + ".");
        }
        membros.put(novo.getMatricula(), novo);
    }

    /** O próprio membro ou o Presidente podem atualizar os dados (não o cargo nem a matrícula). */
    public synchronized void atualizarMembro(String matriculaAutor, String matricula,
                                             String nome, String email, String curso) {
        Membro autor = buscar(matriculaAutor);
        if (!autor.podeAdministrar() && !autor.getMatricula().equals(matricula)) {
            throw new SecurityException("Você só pode atualizar os seus próprios dados.");
        }
        buscar(matricula).atualizarDados(nome, email, curso);
    }

    /** RN03: só o Presidente desliga. Não desliga a si mesmo nem quem coordena um comitê (RN02). */
    public synchronized void desligarMembro(String matriculaAutor, String matricula) {
        exigirAdministrador(matriculaAutor);
        buscar(matricula);
        if (matriculaAutor.equals(matricula)) {
            throw new IllegalStateException("Você não pode desligar a si mesmo.");
        }
        if (coordenaAlgumComite(matricula)) {
            throw new IllegalStateException("Defina outro coordenador no comitê antes de desligar este membro.");
        }
        for (Comite c : comites.values()) c.removerMembro(matricula);
        membros.remove(matricula);
    }

    /** RN08: só o Presidente promove. O objeto é substituído por um novo, a matrícula continua a mesma. */
    public synchronized Membro promover(String matriculaAutor, String matricula) {
        exigirAdministrador(matriculaAutor);
        if (coordenaAlgumComite(matricula)) {
            throw new IllegalStateException("Defina outro coordenador no comitê antes de promover este membro.");
        }
        Membro novo = buscar(matricula).promovido();
        membros.put(matricula, novo);
        return novo;
    }

    /** RN08: só o Presidente rebaixa; ninguém rebaixa a si mesmo; coordenador de comitê precisa ser substituído antes (RN02). */
    public synchronized Membro rebaixar(String matriculaAutor, String matricula) {
        exigirAdministrador(matriculaAutor);
        Membro atual = buscar(matricula);
        if (matriculaAutor.equals(matricula)) {
            throw new IllegalStateException("Você não pode rebaixar a si mesmo.");
        }
        if (atual instanceof Coordenador && coordenaAlgumComite(matricula)) {
            throw new IllegalStateException("Defina outro coordenador no comitê antes de rebaixar este membro.");
        }
        Membro novo = atual.rebaixado();
        membros.put(matricula, novo);
        return novo;
    }

    public synchronized Membro buscar(String matricula) {
        Membro m = matricula == null ? null : membros.get(matricula);
        if (m == null) throw new IllegalArgumentException("Membro não encontrado: " + matricula);
        return m;
    }

    /** Busca por trecho do nome ou da matrícula, ignorando maiúsculas. */
    public synchronized List<Membro> buscarMembros(String trecho) {
        String t = trecho == null ? "" : trecho.trim().toLowerCase();
        List<Membro> resultado = new ArrayList<>();
        for (Membro m : membros.values()) {
            if (m.getNome().toLowerCase().contains(t) || m.getMatricula().toLowerCase().contains(t)) resultado.add(m);
        }
        return resultado;
    }

    public synchronized List<Membro> listarMembros() { return new ArrayList<>(membros.values()); }

    // ---------------------------------------------------------------- comitês

    /** RN03: só o Presidente cria comitês. RN02: nasce com um coordenador que tem o cargo de Coordenador. */
    public synchronized Comite criarComite(String matriculaAutor, String id, String nome, String matriculaCoordenador) {
        exigirAdministrador(matriculaAutor);
        exigirCoordenador(matriculaCoordenador);
        if (id == null || comites.containsKey(id.trim())) {
            throw new IllegalArgumentException("Já existe um comitê com este id.");
        }
        Comite c = new Comite(id, nome, matriculaCoordenador);
        comites.put(c.getId(), c);
        return c;
    }

    public synchronized void renomearComite(String matriculaAutor, String idComite, String novoNome) {
        exigirAdministrador(matriculaAutor);
        buscarComite(idComite).renomear(novoNome);
    }

    /** RN02: o novo coordenador precisa ser um membro com o cargo de Coordenador. */
    public synchronized void definirCoordenador(String matriculaAutor, String idComite, String matriculaCoordenador) {
        exigirAdministrador(matriculaAutor);
        exigirCoordenador(matriculaCoordenador);
        buscarComite(idComite).trocarCoordenador(matriculaCoordenador);
    }

    public synchronized void adicionarMembroAoComite(String matriculaAutor, String idComite, String matricula) {
        exigirAdministrador(matriculaAutor);
        buscar(matricula);
        buscarComite(idComite).adicionarMembro(matricula);
    }

    public synchronized void removerMembroDoComite(String matriculaAutor, String idComite, String matricula) {
        exigirAdministrador(matriculaAutor);
        buscarComite(idComite).removerMembro(matricula);
    }

    public synchronized Comite buscarComite(String idComite) {
        Comite c = idComite == null ? null : comites.get(idComite);
        if (c == null) throw new IllegalArgumentException("Comitê não encontrado: " + idComite);
        return c;
    }

    public synchronized List<Comite> listarComites() { return new ArrayList<>(comites.values()); }

    /** Comitês de que a pessoa participa (usado depois do login, para montar o menu). */
    public synchronized List<Comite> comitesDoMembro(String matricula) {
        List<Comite> resultado = new ArrayList<>();
        for (Comite c : comites.values()) if (c.temMembro(matricula)) resultado.add(c);
        return resultado;
    }

    // ------------------------------------------- consultas usadas pelos gateways

    public synchronized boolean existeMembro(String matricula) {
        return matricula != null && membros.containsKey(matricula);
    }

    public synchronized boolean ehCoordenador(String matricula) {
        return existeMembro(matricula) && membros.get(matricula) instanceof Coordenador;
    }

    public synchronized boolean ehAssessor(String matricula) {
        return existeMembro(matricula) && membros.get(matricula) instanceof Assessor;
    }

    public synchronized boolean existeComite(String idComite) {
        return idComite != null && comites.containsKey(idComite);
    }

    public synchronized boolean membroPertenceAoComite(String matricula, String idComite) {
        return existeComite(idComite) && comites.get(idComite).temMembro(matricula);
    }

    public synchronized boolean ehCoordenadorDoComite(String matricula, String idComite) {
        return existeComite(idComite) && matricula != null
                && matricula.equals(comites.get(idComite).getMatriculaCoordenador());
    }

    // ------------------------------------------------------------ persistência

    /**
     * Substitui todo o estado (carregamento do arquivo). Valida tudo antes de trocar:
     * se algo estiver inconsistente, nada muda e lança IllegalArgumentException.
     */
    public synchronized void restaurar(List<Membro> listaMembros, List<Comite> listaComites) {
        if (listaMembros == null || listaComites == null) throw new IllegalArgumentException("Dados inválidos.");
        Map<String, Membro> novosMembros = new LinkedHashMap<>();
        for (Membro m : listaMembros) {
            if (m == null || novosMembros.put(m.getMatricula(), m) != null) {
                throw new IllegalArgumentException("Membro inválido ou matrícula repetida no arquivo.");
            }
        }
        Map<String, Comite> novosComites = new LinkedHashMap<>();
        for (Comite c : listaComites) {
            if (c == null || novosComites.put(c.getId(), c) != null) {
                throw new IllegalArgumentException("Comitê inválido ou id repetido no arquivo.");
            }
            if (!(novosMembros.get(c.getMatriculaCoordenador()) instanceof Coordenador)) {
                throw new IllegalArgumentException("Coordenador do comitê " + c.getId() + " inválido.");
            }
            for (String matricula : c.getMatriculasMembros()) {
                if (!novosMembros.containsKey(matricula)) {
                    throw new IllegalArgumentException("Comitê " + c.getId() + " tem membro inexistente.");
                }
            }
        }
        membros.clear();
        membros.putAll(novosMembros);
        comites.clear();
        comites.putAll(novosComites);
    }

    // ----------------------------------------------------------------- internos

    private void exigirAdministrador(String matriculaAutor) {
        Membro autor = matriculaAutor == null ? null : membros.get(matriculaAutor);
        if (autor == null || !autor.podeAdministrar()) {
            throw new SecurityException("Apenas o Presidente pode realizar esta operação.");
        }
    }

    private void exigirCoordenador(String matricula) {
        if (!(matricula != null && membros.get(matricula) instanceof Coordenador)) {
            throw new IllegalArgumentException("O coordenador precisa ser um membro cadastrado com o cargo de Coordenador.");
        }
    }

    private boolean coordenaAlgumComite(String matricula) {
        for (Comite c : comites.values()) if (matricula.equals(c.getMatriculaCoordenador())) return true;
        return false;
    }
}
