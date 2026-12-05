package br.ufc.ieee.gestao.relatorio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RelatorioTrimestral {
    private final String idComite;
    private final LocalDate inicio, fim, dataConsulta;
    private final long demandasCriadas, demandasConcluidas, demandasAtrasadas;
    private final List<FrequenciaMembro> frequencias;
    private final List<FeedbackDemanda> feedbacks;

    public RelatorioTrimestral(String idComite, LocalDate inicio, LocalDate fim,
            long criadas, long concluidas, long atrasadas,
            List<FrequenciaMembro> frequencias, List<FeedbackDemanda> feedbacks) {
        this(idComite, inicio, fim, fim, criadas, concluidas, atrasadas, frequencias, feedbacks);
    }

    public RelatorioTrimestral(String idComite, LocalDate inicio, LocalDate fim, LocalDate dataConsulta,
            long criadas, long concluidas, long atrasadas,
            List<FrequenciaMembro> frequencias, List<FeedbackDemanda> feedbacks) {
        this.idComite = idComite;
        this.inicio = inicio;
        this.fim = fim;
        this.dataConsulta = dataConsulta;
        this.demandasCriadas = criadas;
        this.demandasConcluidas = concluidas;
        this.demandasAtrasadas = atrasadas;
        this.frequencias = new ArrayList<>(frequencias);
        this.feedbacks = new ArrayList<>(feedbacks);
    }
    public String idComite() { return idComite; }
    public LocalDate inicio() { return inicio; }
    public LocalDate fim() { return fim; }
    public LocalDate dataConsulta() { return dataConsulta; }
    public long demandasCriadas() { return demandasCriadas; }
    public long demandasConcluidas() { return demandasConcluidas; }
    public long demandasAtrasadas() { return demandasAtrasadas; }
    public List<FrequenciaMembro> frequencias() { return new ArrayList<>(frequencias); }
    public List<FeedbackDemanda> feedbacks() { return new ArrayList<>(feedbacks); }

    public static class FrequenciaMembro {
        private final String matricula;
        private final long presencas, faltas, faltasJustificadas;
        public FrequenciaMembro(String matricula, long presencas, long faltas, long faltasJustificadas) {
            this.matricula = matricula;
            this.presencas = presencas;
            this.faltas = faltas;
            this.faltasJustificadas = faltasJustificadas;
        }
        public String matricula() { return matricula; }
        public long presencas() { return presencas; }
        public long faltas() { return faltas; }
        public long faltasJustificadas() { return faltasJustificadas; }
        // Falta justificada fica fora do total usado para calcular a frequência.
        public boolean temFrequencia() { return presencas + faltas > 0; }
        public double percentualFrequencia() {
            if (!temFrequencia()) throw new IllegalStateException("Sem presencas ou faltas para calcular frequencia.");
            return 100.0 * presencas / (presencas + faltas);
        }
    }

    public static class FeedbackDemanda {
        private final long idDemanda;
        private final String titulo, feedback;
        public FeedbackDemanda(long idDemanda, String titulo, String feedback) {
            this.idDemanda = idDemanda;
            this.titulo = titulo;
            this.feedback = feedback;
        }
        public long idDemanda() { return idDemanda; }
        public String titulo() { return titulo; }
        public String feedback() { return feedback; }
    }
}
