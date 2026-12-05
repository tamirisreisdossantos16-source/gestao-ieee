package br.ufc.ieee.gestao.relatorio;

public class ExportadorTexto implements Exportavel {
    @Override
    public String exportar(RelatorioTrimestral relatorio) {
        StringBuilder texto = new StringBuilder("RELATORIO TRIMESTRAL - COMITE ")
                .append(relatorio.idComite()).append('\n')
                .append("Periodo: ").append(relatorio.inicio()).append(" a ").append(relatorio.fim()).append('\n')
                .append("Demandas criadas: ").append(relatorio.demandasCriadas()).append('\n')
                .append("Demandas concluidas: ").append(relatorio.demandasConcluidas()).append('\n')
                .append("Demandas atrasadas: ").append(relatorio.demandasAtrasadas()).append("\n\nFrequencia:\n");
        relatorio.frequencias().forEach(f -> texto.append(f.matricula()).append(" - presentes: ")
                .append(f.presencas()).append(", faltas: ").append(f.faltas())
                .append(", justificadas: ").append(f.faltasJustificadas()).append('\n'));
        return texto.toString();
    }
}
