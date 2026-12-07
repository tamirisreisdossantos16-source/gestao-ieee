package br.ufc.ieee.gestao.interfacegrafica;

import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import br.ufc.ieee.gestao.relatorio.ExportadorCsv;
import br.ufc.ieee.gestao.relatorio.ExportadorTexto;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestral;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import br.ufc.ieee.gestao.modelo.Demanda;
import javax.swing.*;

/** Telas de demandas, reuniões, presença e relatórios. */
public class TelaGestao extends JFrame {
    private final GestaoDemandasService demandas;
    private final GestaoReunioesService reunioes;
    private final RelatorioTrimestralService relatorios;
    private final String matricula;
    private final String comite;
    private final boolean coordenador;
    private final Runnable aoAlterar;
    private final JTextArea saida = new JTextArea(12, 65);

    public TelaGestao(GestaoDemandasService demandas, GestaoReunioesService reunioes,
                      RelatorioTrimestralService relatorios, String matricula, String comite,
                      boolean coordenador) {
        this(demandas, reunioes, relatorios, matricula, comite, coordenador, () -> { });
    }

    public TelaGestao(GestaoDemandasService demandas, GestaoReunioesService reunioes,
                      RelatorioTrimestralService relatorios, String matricula, String comite,
                      boolean coordenador, Runnable aoAlterar) {
        super("Gestão IEEE - demandas e reuniões");
        this.demandas = demandas;
        this.reunioes = reunioes;
        this.relatorios = relatorios;
        this.matricula = matricula;
        this.comite = comite;
        this.coordenador = coordenador;
        this.aoAlterar = aoAlterar;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JLabel titulo = new JLabel("Gestão IEEE UFC");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        topo.add(titulo);
        topo.add(new JLabel("Comitê: " + comite + " | Matrícula: " + matricula));
        add(topo, BorderLayout.NORTH);
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Demandas", painelDemandas());
        if (coordenador) {
            abas.addTab("Reuniões", painelReunioes());
            abas.addTab("Relatório", painelRelatorio());
        }
        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        saida.setLineWrap(true);
        saida.setWrapStyleWord(true);
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        lateral.add(abas, BorderLayout.NORTH);
        add(lateral, BorderLayout.WEST);
        add(new JScrollPane(saida), BorderLayout.CENTER);
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton limpar = new JButton("Limpar tela");
        limpar.addActionListener(e -> saida.setText(""));
        rodape.add(limpar);
        add(rodape, BorderLayout.SOUTH);
        setSize(900, 520);
        setLocationRelativeTo(null);
    }

    private JPanel painelDemandas() {
        JPanel painel = new JPanel(new GridLayout(0, 1));
        botao(painel, "Listar demandas", () -> {
            saida.setText("");
            List<Demanda> lista = coordenador ? demandas.listarDoComite(matricula, comite) : demandas.listarDoResponsavel(matricula, matricula);
            if (lista.isEmpty()) {
                saida.setText("Nenhuma demanda encontrada.\n");
                return;
            }
            for (Demanda d : lista) {
                saida.append("ID: " + d.getId() + " | Título: " + d.getTitulo() + "\n");
                saida.append("Responsável: " + d.getMatriculaResponsavel() + " | Prazo: "
                        + d.getPrazo() + " | Status: " + d.getStatus() + "\n");
                String descricao = d.getDescricao();
                saida.append("Descrição: " + (descricao == null || descricao.isBlank() ? "Não informada." : descricao) + "\n");
                String feedback = d.getFeedback();
                saida.append("Feedback: " + (feedback == null || feedback.isBlank() ? "Ainda não registrado." : feedback) + "\n\n");
            }
        });
        if (coordenador) {
            botao(painel, "Criar demanda", () -> {
                String[] dados = formulario("Criar demanda", "Matrícula do responsável", "Título", "Descrição", "Prazo (AAAA-MM-DD)");
                if (dados == null) return;
                demandas.criar(matricula, comite, dados[0], dados[1], dados[2], converterData(dados[3]));
                aoAlterar.run();
                saida.append("Demanda criada.\n");
            });
            botao(painel, "Concluir com feedback", () -> {
                String[] dados = formulario("Concluir demanda", "ID da demanda", "Feedback");
                if (dados == null) return;
                demandas.concluir(matricula, Long.parseLong(dados[0]), dados[1]);
                aoAlterar.run();
                saida.append("Demanda concluída.\n");
            });
        } else {
            botao(painel, "Iniciar demanda", () -> { demandas.iniciar(matricula, numero("ID da demanda")); aoAlterar.run(); saida.append("Demanda iniciada.\n"); });
            botao(painel, "Entregar demanda", () -> { demandas.entregar(matricula, numero("ID da demanda")); aoAlterar.run(); saida.append("Demanda entregue.\n"); });
        }
        return painel;
    }

    private JPanel painelReunioes() {
        JPanel painel = new JPanel(new GridLayout(0, 1));
        botao(painel, "Registrar reunião", () -> {
            String[] dados = formulario("Registrar reunião", "Data (AAAA-MM-DD)", "Pauta");
            if (dados == null) return;
            reunioes.registrarReuniao(matricula, comite, converterData(dados[0]), dados[1]);
            aoAlterar.run();
            saida.append("Reunião registrada.\n");
        });
        botao(painel, "Listar reuniões", () -> {
            saida.setText("");
            reunioes.listarDoComiteNoPeriodo(comite, LocalDate.MIN, LocalDate.MAX)
                    .forEach(r -> saida.append(r.getId() + " | " + r.getData() + " | " + r.getPauta() + "\n"));
        });
        botao(painel, "Lançar presença", () -> {
            long id = numero("ID da reunião");
            String membro = pedir("Matrícula do membro");
            String situacao = (String) JOptionPane.showInputDialog(this,
                    "Situação", "Presença", JOptionPane.QUESTION_MESSAGE, null,
                    new String[]{SituacaoPresenca.PRESENTE, SituacaoPresenca.FALTA, SituacaoPresenca.FALTA_JUSTIFICADA}, SituacaoPresenca.PRESENTE);
            if (situacao != null) {
                reunioes.lancarPresenca(matricula, id, membro, situacao);
                aoAlterar.run();
                saida.append("Presença registrada.\n");
            }
        });
        return painel;
    }

    private JPanel painelRelatorio() {
        JPanel painel = new JPanel(new GridLayout(0, 1));
        botao(painel, "Gerar e exportar relatório", () -> {
            LocalDate inicio = data("Início do trimestre");
            LocalDate fim = data("Fim do trimestre");
            if (fim.isBefore(inicio)) throw new IllegalArgumentException("Período inválido.");
            RelatorioTrimestral relatorio = relatorios.gerar(matricula, comite, inicio, fim, LocalDate.now());
            String texto = new ExportadorTexto().exportar(relatorio);
            saida.setText(texto);
            Object[] formatos = {"Texto", "CSV", "Não salvar"};
            int formato = JOptionPane.showOptionDialog(this, "Salvar relatório?", "Exportar",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, formatos, formatos[0]);
            if (formato != 0 && formato != 1) return;
            JFileChooser arquivo = new JFileChooser();
            if (arquivo.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                if (arquivo.getSelectedFile().exists() && JOptionPane.showConfirmDialog(this,
                        "O arquivo já existe. Deseja substituí-lo?", "Confirmar",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                String conteudo = formato == 0 ? texto : new ExportadorCsv().exportar(relatorio);
                try { Files.writeString(arquivo.getSelectedFile().toPath(), conteudo, StandardCharsets.UTF_8); }
                catch (java.io.IOException e) { throw new IllegalStateException("Não foi possível salvar o arquivo.", e); }
            }
        });
        return painel;
    }

    private void botao(JPanel painel, String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> {
            try { acao.run(); }
            catch (IllegalArgumentException | IllegalStateException | SecurityException erro) {
                JOptionPane.showMessageDialog(this, erro.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        painel.add(botao);
    }

    private String pedir(String mensagem) {
        String valor = JOptionPane.showInputDialog(this, mensagem);
        if (valor == null) throw new IllegalArgumentException("Operação cancelada.");
        return valor;
    }

    // Formulário com GridLayout, seguindo os exemplos de interface do professor.
    private String[] formulario(String titulo, String... rotulos) {
        JPanel painel = new JPanel(new GridLayout(rotulos.length, 2, 5, 5));
        JTextField[] campos = new JTextField[rotulos.length];
        for (int i = 0; i < rotulos.length; i++) {
            campos[i] = new JTextField(18);
            painel.add(new JLabel(rotulos[i] + ":"));
            painel.add(campos[i]);
        }
        int resposta = JOptionPane.showConfirmDialog(this, painel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) return null;
        String[] valores = new String[campos.length];
        for (int i = 0; i < campos.length; i++) valores[i] = campos[i].getText().trim();
        return valores;
    }

    private long numero(String mensagem) { return Long.parseLong(pedir(mensagem)); }
    private LocalDate data(String mensagem) { return converterData(pedir(mensagem + " (AAAA-MM-DD)")); }

    private LocalDate converterData(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato AAAA-MM-DD.");
        }
    }
}
