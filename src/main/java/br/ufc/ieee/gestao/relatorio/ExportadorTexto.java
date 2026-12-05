package br.ufc.ieee.gestao.relatorio;

public class ExportadorTexto implements Exportavel {
    @Override
    public String exportar(RelatorioTrimestral relatorio) {
        StringBuilder texto = new StringBuilder("RELATORIO TRIMESTRAL - COMITE ")
                .append(relatorio.idComite()).append('\n')
                .append("Periodo: ").append(relatorio.inicio()).append(" a ").append(relatorio.fim()).append('\n')
                .append("Demandas criadas: ").append(relatorio.demandasCriadas()).append('\n')
                .append("Demandas concluidas: ").append(relatorio.demandasConcluidas()).append('\n')
                .append("Demandas atrasadas em ").append(relatorio.dataConsulta()).append(": ")
                .append(relatorio.demandasAtrasadas()).append("\n\nFrequencia:\n");
        for (RelatorioTrimestral.FrequenciaMembro f : relatorio.frequencias()) {
            texto.append(f.matricula()).append(" - presentes: ")
                .append(f.presencas()).append(", faltas: ").append(f.faltas())
                .append(", justificadas: ").append(f.faltasJustificadas());
            if (f.temFrequencia()) texto.append(String.format(java.util.Locale.ROOT, ", frequencia: %.2f%%", f.percentualFrequencia()));
            else texto.append(", frequencia: sem dados para calculo");
            texto.append('\n');
        }
        if (relatorio.frequencias().isEmpty()) texto.append("Nenhuma presença registrada.\n");
        texto.append("\nFeedbacks registrados:\n");
        for (RelatorioTrimestral.FeedbackDemanda f : relatorio.feedbacks()) {
            texto.append("Demanda ").append(f.idDemanda()).append(" - ").append(f.titulo())
                    .append(": ").append(f.feedback()).append('\n');
        }
        if (relatorio.feedbacks().isEmpty()) texto.append("Nenhum feedback registrado.\n");
        return texto.toString();
    }
}
