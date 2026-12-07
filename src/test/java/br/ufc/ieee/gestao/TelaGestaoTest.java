package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import br.ufc.ieee.gestao.interfacegrafica.TelaGestao;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class TelaGestaoTest {
    @Test
    void coordenadorVeOpcoesEListaReunioes() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Teste de tela requer ambiente grafico.");
        SwingUtilities.invokeAndWait(() -> {
            MembroGateway membros = new MembroGateway() {
                public boolean existe(String matricula) { return true; }
                public boolean ehCoordenador(String matricula) { return true; }
                public boolean ehAssessor(String matricula) { return "ana".equals(matricula); }
            };
            ComiteGateway comites = new ComiteGateway() {
                public boolean existe(String id) { return true; }
                public java.util.List<String> listarMembros(String id) { return new java.util.ArrayList<>(); }
                public boolean membroPertenceAoComite(String matricula, String id) { return true; }
                public boolean ehCoordenadorDoComite(String matricula, String id) { return true; }
            };
            GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
            long id = demandas.criar("coord", "c", "ana", "Organizar evento", "Reservar sala", LocalDate.now().plusDays(1)).getId();
            demandas.entregar("ana", id);
            demandas.concluir("coord", id, "Sala confirmada");
            GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
            reunioes.registrarReuniao("coord", "c", LocalDate.now(), "Pauta IEEE");
            TelaGestao tela = new TelaGestao(demandas, reunioes,
                    new RelatorioTrimestralService(demandas, reunioes), "coord", "c", true);
            try {
                assertNotNull(encontrarBotao(tela, "Criar demanda"));
                assertNotNull(encontrarBotao(tela, "Registrar reunião"));
                assertNotNull(encontrarBotao(tela, "Gerar e exportar relatório"));
                encontrarBotao(tela, "Listar demandas").doClick();
                assertTrue(encontrarArea(tela).getText().contains("Descrição: Reservar sala"));
                assertTrue(encontrarArea(tela).getText().contains("Feedback: Sala confirmada"));
                JButton listar = encontrarBotao(tela, "Listar reuniões");
                assertNotNull(listar);
                listar.doClick();
                assertTrue(encontrarArea(tela).getText().contains("Pauta IEEE"));
            } finally {
                tela.dispose();
            }
        });
    }

    @Test
    void assessorVeSuasDemandasSemBotoesDoCoordenador() throws Exception {
        // Janela Swing precisa de ambiente grafico; o login real depende da Tamiris.
        assumeFalse(GraphicsEnvironment.isHeadless(), "Teste de tela requer ambiente grafico.");
        SwingUtilities.invokeAndWait(() -> {
            MembroGateway membros = new MembroGateway() {
                public boolean existe(String matricula) { return true; }
                public boolean ehCoordenador(String matricula) { return "coord".equals(matricula); }
                public boolean ehAssessor(String matricula) { return !"coord".equals(matricula); }
            };
            ComiteGateway comites = new ComiteGateway() {
                public boolean existe(String id) { return true; }
                public java.util.List<String> listarMembros(String id) { return new java.util.ArrayList<>(); }
                public boolean membroPertenceAoComite(String matricula, String id) { return true; }
                public boolean ehCoordenadorDoComite(String matricula, String id) { return "coord".equals(matricula); }
            };
            GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
            long id = demandas.criar("coord", "c", "ana", "Tarefa da Ana", "Preparar apresentação", LocalDate.now().plusDays(1)).getId();
            demandas.entregar("ana", id);
            demandas.concluir("coord", id, "Bom trabalho");
            demandas.criar("coord", "c", "ana", "Outra tarefa", "", LocalDate.now().plusDays(2));
            demandas.criar("coord", "c", "bia", "Tarefa da Bia", "Descricao particular", LocalDate.now().plusDays(1));
            GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
            RelatorioTrimestralService relatorios = new RelatorioTrimestralService(demandas, reunioes);
            TelaGestao tela = new TelaGestao(demandas, reunioes, relatorios, "ana", "c", false);
            try {
                JButton listar = encontrarBotao(tela, "Listar demandas");
                assertNotNull(listar);
                assertNull(encontrarBotao(tela, "Criar demanda"));
                assertNull(encontrarBotao(tela, "Registrar reunião"));
                listar.doClick();
                JTextArea saida = encontrarArea(tela);
                assertNotNull(saida);
                assertTrue(saida.getText().contains("Tarefa da Ana"));
                assertTrue(saida.getText().contains("Descrição: Preparar apresentação"));
                assertTrue(saida.getText().contains("Feedback: Bom trabalho"));
                assertTrue(saida.getText().contains("Descrição: Não informada."));
                assertTrue(saida.getText().contains("Feedback: Ainda não registrado."));
                assertFalse(saida.getText().contains("Tarefa da Bia"));
                assertFalse(saida.getText().contains("Descricao particular"));
            } finally {
                tela.dispose();
            }
        });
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

    private JTextArea encontrarArea(Container painel) {
        for (Component componente : painel.getComponents()) {
            if (componente instanceof JTextArea) return (JTextArea) componente;
            if (componente instanceof Container) {
                JTextArea encontrada = encontrarArea((Container) componente);
                if (encontrada != null) return encontrada;
            }
        }
        return null;
    }
}
