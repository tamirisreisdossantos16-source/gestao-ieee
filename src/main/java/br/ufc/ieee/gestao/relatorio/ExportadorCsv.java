package br.ufc.ieee.gestao.relatorio;

public class ExportadorCsv implements Exportavel {
    @Override
    public String exportar(RelatorioTrimestral relatorio) {
        // Uma linha por informação, com as mesmas colunas em todo o arquivo.
        StringBuilder csv = new StringBuilder("tipo;identificador;campo;valor\n");
        linha(csv, "resumo", "", "comite", relatorio.idComite());
        linha(csv, "resumo", "", "inicio", relatorio.inicio().toString());
        linha(csv, "resumo", "", "fim", relatorio.fim().toString());
        linha(csv, "resumo", "", "data_consulta", relatorio.dataConsulta().toString());
        linha(csv, "resumo", "", "demandas_criadas", Long.toString(relatorio.demandasCriadas()));
        linha(csv, "resumo", "", "demandas_concluidas", Long.toString(relatorio.demandasConcluidas()));
        linha(csv, "resumo", "", "demandas_atrasadas", Long.toString(relatorio.demandasAtrasadas()));
        for (RelatorioTrimestral.FrequenciaMembro f : relatorio.frequencias()) {
            linha(csv, "frequencia", f.matricula(), "presencas", Long.toString(f.presencas()));
            linha(csv, "frequencia", f.matricula(), "faltas", Long.toString(f.faltas()));
            linha(csv, "frequencia", f.matricula(), "faltas_justificadas", Long.toString(f.faltasJustificadas()));
            String percentual = f.temFrequencia()
                    ? String.format(java.util.Locale.ROOT, "%.2f", f.percentualFrequencia()) : "";
            linha(csv, "frequencia", f.matricula(), "percentual", percentual);
        }
        for (RelatorioTrimestral.FeedbackDemanda f : relatorio.feedbacks()) {
            String id = Long.toString(f.idDemanda());
            linha(csv, "feedback", id, "titulo", f.titulo());
            linha(csv, "feedback", id, "texto", f.feedback());
        }
        return csv.toString();
    }

    private void linha(StringBuilder csv, String tipo, String id, String campo, String valor) {
        csv.append(celula(tipo)).append(';').append(celula(id)).append(';')
                .append(celula(campo)).append(';').append(celula(valor)).append('\n');
    }

    private String celula(String valor) {
        if (valor == null) return "";
        // Aspas protegem textos com ponto e vírgula, aspas ou quebra de linha.
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
