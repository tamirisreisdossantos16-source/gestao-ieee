package br.ufc.ieee.gestao.servico;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import br.ufc.ieee.gestao.modelo.Presenca;
import br.ufc.ieee.gestao.modelo.Reuniao;
import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestaoReunioesService {
    private final MembroGateway membros;
    private final ComiteGateway comites;
    private final List<Reuniao> reunioes = new ArrayList<>();
    private final List<Presenca> presencas = new ArrayList<>();
    private long proximoId = 1;

    public GestaoReunioesService(MembroGateway membros, ComiteGateway comites) {
        this.membros = membros;
        this.comites = comites;
    }

    public Reuniao registrarReuniao(String matriculaCoordenador, String idComite, LocalDate data, String pauta) {
        validarCoordenador(matriculaCoordenador, idComite);
        Reuniao reuniao = new Reuniao(proximoId++, idComite, data, pauta);
        reunioes.add(reuniao);
        return reuniao;
    }

    public void lancarPresenca(String matriculaCoordenador, long idReuniao, String matriculaMembro,
                                String situacao) {
        Reuniao reuniao = buscarReuniao(idReuniao);
        validarCoordenador(matriculaCoordenador, reuniao.getIdComite());
        if (!membros.existe(matriculaMembro)
                || !comites.membroPertenceAoComite(matriculaMembro, reuniao.getIdComite())) {
            throw new IllegalArgumentException("O membro deve pertencer ao comite da reuniao.");
        }
        if (!SituacaoPresenca.valida(situacao)) throw new IllegalArgumentException("Situacao invalida.");
        for (int i = 0; i < presencas.size(); i++) {
            Presenca p = presencas.get(i);
            if (p.getIdReuniao() == idReuniao && p.getMatriculaMembro().equals(matriculaMembro)) {
                presencas.remove(i);
                break;
            }
        }
        presencas.add(new Presenca(idReuniao, matriculaMembro, situacao));
    }

    public List<Reuniao> listarDoComiteNoPeriodo(String idComite, LocalDate inicio, LocalDate fim) {
        List<Reuniao> resultado = new ArrayList<>();
        for (Reuniao r : reunioes) {
            if (r.getIdComite().equals(idComite) && !r.getData().isBefore(inicio) && !r.getData().isAfter(fim)) resultado.add(r);
        }
        return resultado;
    }

    public List<Presenca> listarPresencas(long idReuniao) {
        List<Presenca> resultado = new ArrayList<>();
        for (Presenca p : presencas) if (p.getIdReuniao() == idReuniao) resultado.add(p);
        return resultado;
    }

    public long contarFaltas(String matricula, List<Reuniao> reunioesDoPeriodo) {
        long total = 0;
        for (Reuniao r : reunioesDoPeriodo) {
            for (Presenca p : listarPresencas(r.getId())) {
                if (p.getMatriculaMembro().equals(matricula) && p.contaComoFalta()) total++;
            }
        }
        return total;
    }

    public List<Reuniao> listarTodas() { return new ArrayList<>(reunioes); }
    public List<Presenca> listarTodasPresencas() { return new ArrayList<>(presencas); }

    // Fazer depois (Tamiris): incluir estes dados no armazenamento geral do sistema.
    public void restaurar(List<Reuniao> listaReunioes, List<Presenca> listaPresencas) {
        if (listaReunioes == null || listaPresencas == null) throw new IllegalArgumentException("Dados de reuniao invalidos.");
        long maiorId = 0;
        for (int i = 0; i < listaReunioes.size(); i++) {
            Reuniao r = listaReunioes.get(i);
            if (r == null || r.getId() <= 0 || r.getId() == Long.MAX_VALUE) throw new IllegalArgumentException("Reuniao invalida.");
            for (int j = 0; j < i; j++) if (listaReunioes.get(j).getId() == r.getId()) throw new IllegalArgumentException("ID de reuniao repetido.");
            if (r.getId() > maiorId) maiorId = r.getId();
        }
        for (int i = 0; i < listaPresencas.size(); i++) {
            Presenca p = listaPresencas.get(i);
            if (p == null || !SituacaoPresenca.valida(p.getSituacao()) || p.getMatriculaMembro() == null || p.getMatriculaMembro().isBlank()) throw new IllegalArgumentException("Presenca invalida.");
            boolean encontrou = false;
            for (Reuniao r : listaReunioes) if (r.getId() == p.getIdReuniao()) encontrou = true;
            if (!encontrou) throw new IllegalArgumentException("Presenca sem reuniao.");
            for (int j = 0; j < i; j++) {
                Presenca anterior = listaPresencas.get(j);
                if (anterior.getIdReuniao() == p.getIdReuniao() && anterior.getMatriculaMembro().equals(p.getMatriculaMembro())) throw new IllegalArgumentException("Presenca repetida.");
            }
        }
        reunioes.clear();
        reunioes.addAll(listaReunioes);
        presencas.clear();
        presencas.addAll(listaPresencas);
        proximoId = maiorId + 1;
    }

    private Reuniao buscarReuniao(long id) {
        for (Reuniao r : reunioes) if (r.getId() == id) return r;
        throw new IllegalArgumentException("Reuniao nao encontrada.");
    }

    private void validarCoordenador(String matricula, String idComite) {
        if (!membros.ehCoordenador(matricula) || !comites.ehCoordenadorDoComite(matricula, idComite)) {
            throw new SecurityException("Somente o coordenador do comite pode realizar esta operacao.");
        }
    }
}
