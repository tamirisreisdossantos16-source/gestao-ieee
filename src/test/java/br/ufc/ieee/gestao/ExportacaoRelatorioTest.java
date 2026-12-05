package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.relatorio.ExportadorCsv;
import br.ufc.ieee.gestao.relatorio.ExportadorTexto;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestral;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportacaoRelatorioTest {
    @Test
    void exportaResumoFrequenciaEFeedback() {
        List<RelatorioTrimestral.FrequenciaMembro> frequencias = new ArrayList<>();
        frequencias.add(new RelatorioTrimestral.FrequenciaMembro("123", 2, 1, 3));
        List<RelatorioTrimestral.FeedbackDemanda> feedbacks = new ArrayList<>();
        feedbacks.add(new RelatorioTrimestral.FeedbackDemanda(7, "Plano; inicial", "Bom \"trabalho\"\nEquipe"));
        RelatorioTrimestral relatorio = new RelatorioTrimestral("Comitê", LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31), 4, 2, 1, frequencias, feedbacks);

        String texto = new ExportadorTexto().exportar(relatorio);
        assertTrue(texto.contains("Demandas criadas: 4"));
        assertTrue(texto.contains("123 - presentes: 2, faltas: 1, justificadas: 3"));
        assertTrue(texto.contains("Demanda 7 - Plano; inicial: Bom \"trabalho\"\nEquipe"));

        String csv = new ExportadorCsv().exportar(relatorio);
        assertTrue(csv.contains("\"demandas_criadas\";\"4\""));
        assertTrue(csv.contains("\"frequencia\";\"123\";\"faltas_justificadas\";\"3\""));
        assertTrue(csv.contains("\"feedback\";\"7\";\"titulo\";\"Plano; inicial\""));
        assertTrue(csv.contains("\"feedback\";\"7\";\"texto\";\"Bom \"\"trabalho\"\"\nEquipe\""));
    }

    @Test
    void exportaRelatorioSemRegistros() {
        RelatorioTrimestral relatorio = new RelatorioTrimestral("Comitê", LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31), 0, 0, 0,
                new ArrayList<>(), new ArrayList<>());
        String texto = new ExportadorTexto().exportar(relatorio);
        assertTrue(texto.contains("Nenhuma presença registrada."));
        assertTrue(texto.contains("Nenhum feedback registrado."));
        assertTrue(new ExportadorCsv().exportar(relatorio).contains("\"demandas_concluidas\";\"0\""));
    }
}
