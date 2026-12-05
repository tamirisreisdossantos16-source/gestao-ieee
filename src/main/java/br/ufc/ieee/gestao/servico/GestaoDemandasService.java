package br.ufc.ieee.gestao.servico;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import br.ufc.ieee.gestao.modelo.Demanda;
import br.ufc.ieee.gestao.modelo.StatusDemanda;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GestaoDemandasService {
    private final MembroGateway membros;
    private final ComiteGateway comites;
    private final List<Demanda> demandas = new ArrayList<>();
    private long proximoId = 1;

    public GestaoDemandasService(MembroGateway membros, ComiteGateway comites) {
        this.membros = membros;
        this.comites = comites;
    }

    public Demanda criar(String matriculaCoordenador, String idComite, String matriculaResponsavel,
                         String titulo, String descricao, LocalDate prazo) {
        validarCoordenador(matriculaCoordenador, idComite);
        if (!membros.existe(matriculaResponsavel)
                || !comites.membroPertenceAoComite(matriculaResponsavel, idComite)) {
            throw new IllegalArgumentException("O responsavel deve ser membro do proprio comite.");
        }
        Demanda demanda = new Demanda(proximoId++, idComite, matriculaResponsavel,
                titulo, descricao, prazo);
        demandas.add(demanda);
        return demanda;
    }

    public void iniciar(String matriculaAssessor, long idDemanda) {
        Demanda demanda = buscar(idDemanda);
        validarAssessorResponsavel(matriculaAssessor, demanda);
        demanda.atualizarAndamento();
    }

    public void entregar(String matriculaAssessor, long idDemanda) {
        Demanda demanda = buscar(idDemanda);
        validarAssessorResponsavel(matriculaAssessor, demanda);
        demanda.registrarEntrega();
    }

    public void concluir(String matriculaCoordenador, long idDemanda, String feedback) {
        Demanda demanda = buscar(idDemanda);
        validarCoordenador(matriculaCoordenador, demanda.getIdComite());
        demanda.concluir(feedback);
    }

    public List<Demanda> listarDoComite(String idComite) {
        List<Demanda> resultado = new ArrayList<>();
        for (Demanda d : demandas) if (d.getIdComite().equals(idComite)) resultado.add(d);
        resultado.sort((a, b) -> a.getPrazo().compareTo(b.getPrazo()));
        return resultado;
    }

    public List<Demanda> listarDoResponsavel(String matricula) {
        List<Demanda> resultado = new ArrayList<>();
        for (Demanda d : demandas) if (d.getMatriculaResponsavel().equals(matricula)) resultado.add(d);
        resultado.sort((a, b) -> a.getPrazo().compareTo(b.getPrazo()));
        return resultado;
    }

    public long contarPorStatus(String idComite, StatusDemanda status) {
        long total = 0;
        for (Demanda d : listarDoComite(idComite)) if (d.getStatus() == status) total++;
        return total;
    }

    public long contarAtrasadas(String idComite, LocalDate hoje) {
        long total = 0;
        for (Demanda d : listarDoComite(idComite)) if (d.estaAtrasada(hoje)) total++;
        return total;
    }

    // Fazer depois (Tamiris): incluir estes dados no armazenamento geral do sistema.
    public List<Demanda> listarTodas() { return new ArrayList<>(demandas); }

    public void restaurar(List<Demanda> lista) {
        if (lista == null) throw new IllegalArgumentException("Lista de demandas invalida.");
        long maiorId = 0;
        for (int i = 0; i < lista.size(); i++) {
            Demanda d = lista.get(i);
            if (d == null || d.getId() <= 0 || d.getId() == Long.MAX_VALUE) throw new IllegalArgumentException("Demanda invalida.");
            for (int j = 0; j < i; j++) if (lista.get(j).getId() == d.getId()) throw new IllegalArgumentException("ID de demanda repetido.");
            if (d.getId() > maiorId) maiorId = d.getId();
        }
        demandas.clear();
        demandas.addAll(lista);
        proximoId = maiorId + 1;
    }

    private Demanda buscar(long id) {
        for (Demanda d : demandas) if (d.getId() == id) return d;
        throw new IllegalArgumentException("Demanda nao encontrada.");
    }

    private void validarCoordenador(String matricula, String idComite) {
        if (!membros.ehCoordenador(matricula) || !comites.ehCoordenadorDoComite(matricula, idComite)) {
            throw new SecurityException("Somente o coordenador do comite pode realizar esta operacao.");
        }
    }

    private void validarAssessorResponsavel(String matricula, Demanda demanda) {
        if (!membros.ehAssessor(matricula) || !demanda.getMatriculaResponsavel().equals(matricula)) {
            throw new SecurityException("O assessor pode atualizar somente as demandas atribuidas a ele.");
        }
    }
}
