package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import br.ufc.ieee.gestao.interfacegrafica.TelaGestao;
import br.ufc.ieee.gestao.interfacegrafica.JanelaPrincipal;
import br.ufc.ieee.gestao.integracao.ContextoGestao;
import br.ufc.ieee.gestao.integracao.MembroGatewayImpl;
import br.ufc.ieee.gestao.integracao.ComiteGatewayImpl;
import br.ufc.ieee.gestao.persistencia.ArmazenamentoArquivo;
import br.ufc.ieee.gestao.servico.SistemaIEEE;
import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import br.ufc.ieee.gestao.modelo.StatusDemanda;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class FormulariosGestaoTest {
    @TempDir Path diretorio;

    // Fazer depois (Tamiris): repetir os fluxos com login e cadastros reais.
    private final MembroGateway membros = new MembroGateway() {
        public boolean existe(String matricula) { return "coord".equals(matricula) || "ana".equals(matricula); }
        public boolean ehCoordenador(String matricula) { return "coord".equals(matricula); }
        public boolean ehAssessor(String matricula) { return "ana".equals(matricula); }
    };
    private final ComiteGateway comites = new ComiteGateway() {
        public boolean existe(String id) { return "c".equals(id); }
        public java.util.List<String> listarMembros(String id) { return new java.util.ArrayList<>(); }
        public boolean membroPertenceAoComite(String matricula, String id) { return existe(id) && membros.existe(matricula); }
        public boolean ehCoordenadorDoComite(String matricula, String id) { return existe(id) && membros.ehCoordenador(matricula); }
    };

    @Test
    void integraLoginCadastrosDemandasEArquivo() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Teste requer ambiente grafico.");
        String arquivo = diretorio.resolve("sistema.dat").toString();
        JanelaPrincipal[] principal = new JanelaPrincipal[1];
        SwingUtilities.invokeAndWait(() -> {
            principal[0] = new JanelaPrincipal(arquivo);
            String data = LocalDate.now().toString();
            executar(principal[0], "Cadastrar primeiro presidente", (Object) new String[]{"Presidente", "P1", "", "", data});
            executar(principal[0], "Entrar", "P1");
            assertTrue(encontrarBotao(principal[0], "Cadastrar membro").getParent().isVisible());
            executar(principal[0], "Cadastrar membro", "Coordenador", new String[]{"Coord", "C1", "", "", data});
            executar(principal[0], "Cadastrar membro", "Assessor", new String[]{"Ana", "A1", "", "", data});
            executar(principal[0], "Criar comitê", (Object) new String[]{"tec", "Técnico", "C1"});
            executar(principal[0], "Adicionar membro ao comitê", (Object) new String[]{"tec", "A1"});
            executar(principal[0], "Entrar", "C1");
            executar(principal[0], "Abrir demandas e reuniões", "SELECIONAR_COMITE");
        });
        SwingUtilities.invokeAndWait(() -> {
            TelaGestao tela = encontrarTela();
            assertNotNull(tela);
            executar(tela, "Criar demanda", (Object) new String[]{"A1", "Organizar", "Reservar sala", LocalDate.now().plusDays(7).toString()});
            executar(principal[0], "Entrar", "A1");
            assertFalse(encontrarBotao(principal[0], "Cadastrar membro").getParent().isVisible());
            executar(principal[0], "Abrir demandas e reuniões", "SELECIONAR_COMITE");
        });
        SwingUtilities.invokeAndWait(() -> {
            TelaGestao tela = encontrarTela();
            assertNotNull(tela);
            executar(tela, "Entregar demanda", "1");
            executar(principal[0], "Entrar", "C1");
            executar(principal[0], "Abrir demandas e reuniões", "SELECIONAR_COMITE");
        });
        SwingUtilities.invokeAndWait(() -> {
            TelaGestao tela = encontrarTela();
            assertNotNull(tela);
            executar(tela, "Concluir com feedback", (Object) new String[]{"1", "Tudo certo"});
            encontrarBotao(principal[0], "Sair da conta").doClick();
            principal[0].dispose();
        });
        SistemaIEEE sistema = new SistemaIEEE();
        ContextoGestao contexto = new ContextoGestao(new MembroGatewayImpl(sistema), new ComiteGatewayImpl(sistema));
        assertTrue(ArmazenamentoArquivo.carregar(arquivo, sistema, contexto));
        assertTrue(sistema.membroPertenceAoComite("A1", "tec"));
        assertEquals("Tudo certo", contexto.obterDados().getDemandas().get(0).getFeedback());
        assertEquals(StatusDemanda.CONCLUIDA, contexto.obterDados().getDemandas().get(0).getStatus());
        JanelaPrincipal[] reaberta = new JanelaPrincipal[1];
        SwingUtilities.invokeAndWait(() -> {
            reaberta[0] = new JanelaPrincipal(arquivo);
            executar(reaberta[0], "Entrar", "C1");
            executar(reaberta[0], "Abrir demandas e reuniões", "SELECIONAR_COMITE");
        });
        SwingUtilities.invokeAndWait(() -> {
            TelaGestao tela = encontrarTela();
            assertNotNull(tela);
            encontrarBotao(tela, "Listar demandas").doClick();
            assertTrue(encontrarTexto(tela).getText().contains("Feedback: Tudo certo"));
            encontrarBotao(reaberta[0], "Sair da conta").doClick();
            reaberta[0].dispose();
        });
    }

    @Test
    void preencheFormulariosDeDemandasReunioesEPresenca() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Teste requer ambiente grafico.");
        SwingUtilities.invokeAndWait(() -> {
            GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
            GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
            RelatorioTrimestralService relatorios = new RelatorioTrimestralService(demandas, reunioes);
            TelaGestao coord = new TelaGestao(demandas, reunioes, relatorios, "coord", "c", true);
            TelaGestao ana = new TelaGestao(demandas, reunioes, relatorios, "ana", "c", false);
            try {
                executar(coord, "Criar demanda", (Object) new String[]{"ana", "Planejar evento", "Preparar sala", LocalDate.now().plusDays(3).toString()});
                assertEquals(1, demandas.listarDoResponsavel("ana", "ana").size());
                executar(ana, "Iniciar demanda", "1");
                assertEquals(StatusDemanda.EM_ANDAMENTO, demandas.listarDoResponsavel("ana", "ana").get(0).getStatus());
                executar(ana, "Entregar demanda", "1");
                assertEquals(StatusDemanda.ENTREGUE, demandas.listarDoResponsavel("ana", "ana").get(0).getStatus());
                executar(coord, "Concluir com feedback", (Object) new String[]{"1", "Boa entrega"});
                assertEquals("Boa entrega", demandas.listarDoResponsavel("ana", "ana").get(0).getFeedback());
                executar(coord, "Registrar reunião", (Object) new String[]{LocalDate.now().toString(), "Planejamento"});
                assertEquals(1, reunioes.listarTodas().size());
                executar(coord, "Lançar presença", "1", "ana", SituacaoPresenca.FALTA_JUSTIFICADA);
                assertEquals(SituacaoPresenca.FALTA_JUSTIFICADA, reunioes.listarPresencas(1).get(0).getSituacao());
            } finally {
                coord.dispose();
                ana.dispose();
            }
        });
    }

    @Test
    void dataInvalidaMostraAvisoESalvamentoDeRelatorioFunciona() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Teste requer ambiente grafico.");
        Path arquivo = diretorio.resolve("relatorio.txt");
        Path arquivoCsv = diretorio.resolve("relatorio.csv");
        SwingUtilities.invokeAndWait(() -> {
            GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
            GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
            TelaGestao tela = new TelaGestao(demandas, reunioes,
                    new RelatorioTrimestralService(demandas, reunioes), "coord", "c", true);
            try {
                executar(tela, "Criar demanda", new String[]{"ana", "Tarefa", "", "data inválida"}, "AVISO");
                assertTrue(demandas.listarDoComite("coord", "c").isEmpty());
                executar(tela, "Criar demanda", "CANCELAR");
                assertTrue(demandas.listarDoComite("coord", "c").isEmpty());
                String hoje = LocalDate.now().toString();
                executar(tela, "Gerar e exportar relatório", hoje, hoje, "Texto", arquivo.toFile());
                executar(tela, "Gerar e exportar relatório", hoje, hoje, "CSV", arquivoCsv.toFile());
            } finally {
                tela.dispose();
            }
        });
        assertTrue(Files.readString(arquivo, StandardCharsets.UTF_8).contains("RELATORIO TRIMESTRAL"));
        assertTrue(Files.readString(arquivoCsv, StandardCharsets.UTF_8).contains("demandas_criadas"));
    }

    // O Timer responde aos diálogos Swing como uma pessoa preenchendo os campos.
    private void executar(Container tela, String nomeBotao, Object... respostas) {
        JButton botao = encontrarBotao(tela, nomeBotao);
        assertNotNull(botao, nomeBotao);
        int[] indice = {0};
        int[] tentativas = {0};
        String[] erro = {null};
        Timer timer = new Timer(80, null);
        timer.addActionListener(e -> {
            if (++tentativas[0] > 100) {
                erro[0] = "Diálogo não encontrado: " + nomeBotao;
                timer.stop();
                for (Window janela : Window.getWindows()) if (janela instanceof Dialog && janela.isShowing()) janela.dispose();
                return;
            }
            for (Window janela : Window.getWindows()) {
                if (!(janela instanceof Dialog) || !janela.isShowing()) continue;
                Object resposta = respostas[indice[0]];
                JFileChooser seletor = encontrarSeletor((Container) janela);
                if (seletor != null && resposta instanceof File) {
                    seletor.setSelectedFile((File) resposta);
                    indice[0]++;
                    seletor.approveSelection();
                } else {
                    JOptionPane painel = encontrarPainel((Container) janela);
                    if (painel == null) continue;
                    if (resposta instanceof String[]) {
                        List<JTextField> campos = new ArrayList<>();
                        coletarCampos(painel, campos);
                        String[] valores = (String[]) resposta;
                        if (campos.size() != valores.length) {
                            erro[0] = "Quantidade de campos inesperada em " + nomeBotao;
                            timer.stop();
                            janela.dispose();
                            return;
                        }
                        for (int i = 0; i < valores.length; i++) campos.get(i).setText(valores[i]);
                        indice[0]++;
                        painel.setValue(JOptionPane.OK_OPTION);
                    } else if ("SELECIONAR_COMITE".equals(resposta)) {
                        painel.setInputValue(painel.getSelectionValues()[0]);
                        indice[0]++;
                        painel.setValue(JOptionPane.OK_OPTION);
                    } else if ("CANCELAR".equals(resposta)) {
                        indice[0]++;
                        painel.setValue(JOptionPane.CANCEL_OPTION);
                    } else if ("AVISO".equals(resposta)) {
                        if (!String.valueOf(painel.getMessage()).contains("Data inválida")) erro[0] = "Aviso de data inválida não apareceu.";
                        indice[0]++;
                        painel.setValue(JOptionPane.OK_OPTION);
                    } else if (("Texto".equals(resposta) || "CSV".equals(resposta)) && painel.getOptions() != null) {
                        indice[0]++;
                        painel.setValue(resposta);
                    } else {
                        painel.setInputValue(resposta);
                        indice[0]++;
                        painel.setValue(JOptionPane.OK_OPTION);
                    }
                }
                if (indice[0] == respostas.length) timer.stop();
                break;
            }
        });
        timer.start();
        try { botao.doClick(); } finally { timer.stop(); }
        assertNull(erro[0]);
        assertEquals(respostas.length, indice[0], "Todos os diálogos devem ser preenchidos.");
    }

    private TelaGestao encontrarTela() {
        for (Window janela : Window.getWindows()) {
            if (janela instanceof TelaGestao && janela.isShowing()) return (TelaGestao) janela;
        }
        return null;
    }

    private JTextArea encontrarTexto(Container painel) {
        for (Component componente : painel.getComponents()) {
            if (componente instanceof JTextArea) return (JTextArea) componente;
            if (componente instanceof Container) {
                JTextArea encontrado = encontrarTexto((Container) componente);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private void coletarCampos(Container painel, List<JTextField> campos) {
        for (Component componente : painel.getComponents()) {
            if (componente instanceof JTextField) campos.add((JTextField) componente);
            else if (componente instanceof Container) coletarCampos((Container) componente, campos);
        }
    }

    private JButton encontrarBotao(Container painel, String texto) {
        for (Component componente : painel.getComponents()) {
            if (componente instanceof JButton && texto.equals(((JButton) componente).getText())) return (JButton) componente;
            if (componente instanceof Container) {
                JButton encontrado = encontrarBotao((Container) componente, texto);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private JFileChooser encontrarSeletor(Container painel) {
        for (Component componente : painel.getComponents()) {
            if (componente instanceof JFileChooser) return (JFileChooser) componente;
            if (componente instanceof Container) {
                JFileChooser encontrado = encontrarSeletor((Container) componente);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private JOptionPane encontrarPainel(Container painel) {
        for (Component componente : painel.getComponents()) {
            if (componente instanceof JOptionPane) return (JOptionPane) componente;
            if (componente instanceof Container) {
                JOptionPane encontrado = encontrarPainel((Container) componente);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }
}
