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
                public boolean ehAssessor(String matricula) { return false; }
            };
            ComiteGateway comites = new ComiteGateway() {
                public boolean existe(String id) { return true; }
                public boolean membroPertenceAoComite(String matricula, String id) { return true; }
                public boolean ehCoordenadorDoComite(String matricula, String id) { return true; }
            };
            GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
            GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
            reunioes.registrarReuniao("coord", "c", LocalDate.now(), "Pauta IEEE");
            TelaGestao tela = new TelaGestao(demandas, reunioes,
                    new RelatorioTrimestralService(demandas, reunioes), "coord", "c", true);
            try {
                assertNotNull(encontrarBotao(tela, "Criar demanda"));
                assertNotNull(encontrarBotao(tela, "Registrar reunião"));
                assertNotNull(encontrarBotao(tela, "Gerar e exportar relatório"));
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
                public boolean membroPertenceAoComite(String matricula, String id) { return true; }
                public boolean ehCoordenadorDoComite(String matricula, String id) { return "coord".equals(matricula); }
            };
            GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
            demandas.criar("coord", "c", "ana", "Tarefa da Ana", "", LocalDate.now().plusDays(1));
            demandas.criar("coord", "c", "bia", "Tarefa da Bia", "", LocalDate.now().plusDays(1));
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
                assertFalse(saida.getText().contains("Tarefa da Bia"));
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
