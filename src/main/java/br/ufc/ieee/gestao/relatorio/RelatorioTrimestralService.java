package br.ufc.ieee.gestao.relatorio;

import br.ufc.ieee.gestao.modelo.Demanda;
import br.ufc.ieee.gestao.modelo.Presenca;
import br.ufc.ieee.gestao.modelo.Reuniao;
import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RelatorioTrimestralService {
    private final GestaoDemandasService demandas;
    private final GestaoReunioesService reunioes;
    private final ComiteGateway comites;

    public RelatorioTrimestralService(GestaoDemandasService demandas, GestaoReunioesService reunioes) {
        this(demandas, reunioes, null);
    }

    public RelatorioTrimestralService(GestaoDemandasService demandas, GestaoReunioesService reunioes, ComiteGateway comites) {
        this.demandas = demandas;
        this.reunioes = reunioes;
        this.comites = comites;
    }

    public RelatorioTrimestral gerar(String matriculaCoordenador, String idComite, LocalDate inicio, LocalDate fim, LocalDate hoje) {
        if (idComite == null || idComite.isBlank() || inicio == null || fim == null || hoje == null
                || fim.isBefore(inicio) || inicio.isAfter(hoje)) {
            throw new IllegalArgumentException("Comite ou periodo invalido.");
        }
        // Critério adotado: abertas e vencidas no fim do período ou hoje, se ainda estiver em andamento.
        // Fazer depois (equipe): confirmar o critério, pois a proposta não define a contagem de atrasos.
        LocalDate dataConsulta = fim.isAfter(hoje) ? hoje : fim;
        List<Demanda> demandasDoComite = demandas.listarDoComite(matriculaCoordenador, idComite);
        long criadas = 0;
        long concluidas = 0;
        long atrasadas = 0;
        List<RelatorioTrimestral.FeedbackDemanda> feedbacks = new ArrayList<>();
        for (Demanda demanda : demandasDoComite) {
            if (noPeriodo(demanda.getDataCriacao(), inicio, dataConsulta)) criadas++;
            if (noPeriodo(demanda.getDataConclusao(), inicio, dataConsulta)) {
                concluidas++;
                feedbacks.add(new RelatorioTrimestral.FeedbackDemanda(
                        demanda.getId(), demanda.getTitulo(), demanda.getFeedback()));
            }
            if (demanda.estaAtrasada(dataConsulta)) atrasadas++;
        }
        List<Reuniao> reunioesDoPeriodo = reunioes.listarDoComiteNoPeriodo(idComite, inicio, dataConsulta);
        Map<String, List<Presenca>> porMembro = new HashMap<>();
        if (comites != null) {
            for (String matricula : comites.listarMembros(idComite)) {
                porMembro.put(matricula, new ArrayList<>());
            }
        }
        for (Reuniao reuniao : reunioesDoPeriodo) {
            for (Presenca presenca : reunioes.listarPresencas(reuniao.getId())) {
                String matricula = presenca.getMatriculaMembro();
                if (!porMembro.containsKey(matricula)) porMembro.put(matricula, new ArrayList<>());
                porMembro.get(matricula).add(presenca);
            }
        }

        List<RelatorioTrimestral.FrequenciaMembro> frequencias = new ArrayList<>();
        for (String matricula : porMembro.keySet()) {
            frequencias.add(frequencia(matricula, porMembro.get(matricula)));
        }
        frequencias.sort((a, b) -> a.matricula().compareTo(b.matricula()));
        return new RelatorioTrimestral(idComite, inicio, fim, dataConsulta, criadas, concluidas, atrasadas, frequencias, feedbacks);
    }

    private boolean noPeriodo(LocalDate data, LocalDate inicio, LocalDate fim) {
        return data != null && !data.isBefore(inicio) && !data.isAfter(fim);
    }

    private RelatorioTrimestral.FrequenciaMembro frequencia(String matricula, List<Presenca> presencas) {
        long presentes = 0, faltas = 0, justificadas = 0;
        for (Presenca p : presencas) {
            if (SituacaoPresenca.PRESENTE.equals(p.getSituacao())) presentes++;
            else if (p.contaComoFalta()) faltas++;
            else if (SituacaoPresenca.FALTA_JUSTIFICADA.equals(p.getSituacao())) justificadas++;
        }
        return new RelatorioTrimestral.FrequenciaMembro(matricula, presentes, faltas, justificadas);
    }
}
