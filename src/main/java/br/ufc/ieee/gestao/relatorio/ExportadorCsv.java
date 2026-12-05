package br.ufc.ieee.gestao.relatorio;

public class ExportadorCsv implements Exportavel {
    @Override
    public String exportar(RelatorioTrimestral relatorio) {
        StringBuilder csv = new StringBuilder("matricula;presencas;faltas;faltas_justificadas\n");
        relatorio.frequencias().forEach(f -> csv.append(f.matricula()).append(';')
                .append(f.presencas()).append(';').append(f.faltas()).append(';')
                .append(f.faltasJustificadas()).append('\n'));
        return csv.toString();
    }
}
