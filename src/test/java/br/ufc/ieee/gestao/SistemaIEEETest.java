package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.integracao.ComiteGatewayImpl;
import br.ufc.ieee.gestao.integracao.ContextoGestao;
import br.ufc.ieee.gestao.integracao.DadosGestao;
import br.ufc.ieee.gestao.integracao.MembroGatewayImpl;
import br.ufc.ieee.gestao.modelo.Assessor;
import br.ufc.ieee.gestao.modelo.Coordenador;
import br.ufc.ieee.gestao.modelo.Membro;
import br.ufc.ieee.gestao.modelo.Presidente;
import br.ufc.ieee.gestao.modelo.Presenca;
import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import br.ufc.ieee.gestao.persistencia.ArmazenamentoArquivo;
import br.ufc.ieee.gestao.persistencia.DadosSistema;
import br.ufc.ieee.gestao.servico.SistemaIEEE;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestral;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class SistemaIEEETest {
    @TempDir Path diretorio;
    private static final LocalDate HOJE = LocalDate.of(2026, 11, 20);

    private SistemaIEEE novoSistema() {
        SistemaIEEE s = new SistemaIEEE();
        s.cadastrarPresidenteInicial("Pres", "P1", "p@x", "CC", HOJE);
        s.cadastrarMembro("P1", new Coordenador("Coord", "C1", "c@x", "CC", HOJE));
        s.cadastrarMembro("P1", new Assessor("Ana", "A1", "a@x", "CC", HOJE));
        s.cadastrarMembro("P1", new Assessor("Bia", "A2", "b@x", "CC", HOJE));
        return s;
    }

    @Test
    void rn01MatriculaDuplicadaEhRejeitada() {
        SistemaIEEE s = novoSistema();
        assertThrows(IllegalArgumentException.class,
                () -> s.cadastrarMembro("P1", new Assessor("Outra", "A1", "", "", HOJE)));
        assertEquals(4, s.listarMembros().size());
    }

    @Test
    void rn03SoOPresidenteCadastraDesligaECriaComites() {
        SistemaIEEE s = novoSistema();
        assertThrows(SecurityException.class,
                () -> s.cadastrarMembro("C1", new Assessor("X", "X1", "", "", HOJE)));
        assertThrows(SecurityException.class, () -> s.criarComite("C1", "tec", "Técnico", "C1"));
        assertThrows(SecurityException.class, () -> s.desligarMembro("A1", "A2"));
        assertThrows(SecurityException.class, () -> s.promover("C1", "A1"));
    }

    @Test
    void presidenteInicialSoComSistemaVazio() {
        SistemaIEEE s = novoSistema();
        assertThrows(IllegalStateException.class,
                () -> s.cadastrarPresidenteInicial("Outro", "P2", "", "", HOJE));
    }

    @Test
    void rn02ComiteExigeCoordenadorComCargoDeCoordenador() {
        SistemaIEEE s = novoSistema();
        assertThrows(IllegalArgumentException.class, () -> s.criarComite("P1", "tec", "Técnico", "A1"));
        assertThrows(IllegalArgumentException.class, () -> s.criarComite("P1", "tec", "Técnico", "nao-existe"));
        s.criarComite("P1", "tec", "Técnico", "C1");
        assertTrue(s.ehCoordenadorDoComite("C1", "tec"));
        assertTrue(s.membroPertenceAoComite("C1", "tec"));
        assertThrows(IllegalArgumentException.class, () -> s.definirCoordenador("P1", "tec", "A1"));
        assertThrows(IllegalArgumentException.class, () -> s.criarComite("P1", "tec", "Repetido", "C1"));
    }

    @Test
    void promocaoTrocaOCargoMasMantemMatriculaEDados() {
        SistemaIEEE s = novoSistema();
        Membro antes = s.buscar("A1");
        Membro depois = s.promover("P1", "A1");
        assertTrue(depois instanceof Coordenador);
        assertEquals("A1", depois.getMatricula());
        assertEquals(antes.getNome(), depois.getNome());
        assertTrue(s.ehCoordenador("A1"));
        assertFalse(s.ehAssessor("A1"));
        assertEquals(4, s.listarMembros().size());
    }

    @Test
    void permissaoValeNaHoraPoisConsultaOCargoAtual() {
        SistemaIEEE s = novoSistema();
        s.promover("P1", "C1");           // C1 vira Presidente
        s.cadastrarMembro("C1", new Assessor("Novo", "N1", "", "", HOJE)); // já pode, sem novo login
        s.rebaixar("P1", "C1");           // C1 volta a Coordenador
        assertThrows(SecurityException.class,
                () -> s.cadastrarMembro("C1", new Assessor("Outro", "N2", "", "", HOJE)));
    }

    @Test
    void rn08LimitesDaEscadaEAutoRebaixamento() {
        SistemaIEEE s = novoSistema();
        assertThrows(IllegalStateException.class, () -> s.promover("P1", "P1"));   // já é o máximo
        assertThrows(IllegalStateException.class, () -> s.rebaixar("P1", "A1"));   // já é o mínimo
        assertThrows(IllegalStateException.class, () -> s.rebaixar("P1", "P1"));   // a si mesmo
        assertTrue(s.rebaixar("P1", "C1") instanceof Assessor);
    }

    @Test
    void coordenadorDeComiteNaoPodeSerRebaixadoNemDesligadoAteHaverSubstituto() {
        SistemaIEEE s = novoSistema();
        s.cadastrarMembro("P1", new Coordenador("Coord2", "C2", "", "", HOJE));
        s.criarComite("P1", "tec", "Técnico", "C1");
        assertThrows(IllegalStateException.class, () -> s.rebaixar("P1", "C1"));
        assertThrows(IllegalStateException.class, () -> s.desligarMembro("P1", "C1"));
        s.definirCoordenador("P1", "tec", "C2");
        assertTrue(s.membroPertenceAoComite("C1", "tec"));   // continua membro
        s.rebaixar("P1", "C1");
        s.desligarMembro("P1", "C1");
        assertFalse(s.existeMembro("C1"));
        assertFalse(s.membroPertenceAoComite("C1", "tec"));  // saiu das listas dos comitês
    }

    @Test
    void comiteNaoPermiteRemoverOCoordenador() {
        SistemaIEEE s = novoSistema();
        s.criarComite("P1", "tec", "Técnico", "C1");
        s.adicionarMembroAoComite("P1", "tec", "A1");
        assertThrows(IllegalStateException.class, () -> s.removerMembroDoComite("P1", "tec", "C1"));
        s.removerMembroDoComite("P1", "tec", "A1");
        assertFalse(s.membroPertenceAoComite("A1", "tec"));
    }

    @Test
    void buscaPorNomeOuMatricula() {
        SistemaIEEE s = novoSistema();
        assertEquals(1, s.buscarMembros("an").size());
        assertEquals(1, s.buscarMembros("c1").size());
        assertEquals(4, s.buscarMembros("").size());
    }

    @Test
    void integracaoComOCodigoDoRenanUsandoOsGatewaysReais() {
        SistemaIEEE s = novoSistema();
        s.criarComite("P1", "tec", "Técnico", "C1");
        s.adicionarMembroAoComite("P1", "tec", "A1");
        ContextoGestao contexto = new ContextoGestao(new MembroGatewayImpl(s), new ComiteGatewayImpl(s));
        assertTrue(contexto.validarAcesso("C1", "tec"));
        assertFalse(contexto.validarAcesso("A1", "tec"));
        assertThrows(SecurityException.class, () -> contexto.validarAcesso("A2", "tec")); // fora do comitê
        assertThrows(SecurityException.class, () -> contexto.validarAcesso("P1", "tec")); // presidente não está no comitê
    }

    @Test
    void relatorioIncluiMembrosSemPresencaLancada() {
        SistemaIEEE s = novoSistema();
        s.criarComite("P1", "tec", "Técnico", "C1");
        s.adicionarMembroAoComite("P1", "tec", "A1");
        MembroGatewayImpl membros = new MembroGatewayImpl(s);
        ComiteGatewayImpl comites = new ComiteGatewayImpl(s);
        GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
        GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
        RelatorioTrimestralService relatorios = new RelatorioTrimestralService(demandas, reunioes, comites);
        RelatorioTrimestral resultado = relatorios.gerar("C1", "tec", HOJE, HOJE, HOJE);
        assertEquals(2, resultado.frequencias().size());
        assertFalse(resultado.frequencias().get(0).temFrequencia());
        assertFalse(resultado.frequencias().get(1).temFrequencia());
    }

    @Test
    void salvarECarregarTudoEmUmArquivo() throws Exception {
        Path arquivo = Files.createTempFile("ieee", ".dat");
        Files.delete(arquivo);
        SistemaIEEE s = novoSistema();
        s.criarComite("P1", "tec", "Técnico", "C1");
        s.adicionarMembroAoComite("P1", "tec", "A1");
        s.promover("P1", "A2");
        ContextoGestao contexto = new ContextoGestao(new MembroGatewayImpl(s), new ComiteGatewayImpl(s));
        assertFalse(ArmazenamentoArquivo.carregar(arquivo.toString(), s, contexto)); // ainda não existe
        ArmazenamentoArquivo.salvar(arquivo.toString(), s, contexto);

        SistemaIEEE s2 = new SistemaIEEE();
        ContextoGestao contexto2 = new ContextoGestao(new MembroGatewayImpl(s2), new ComiteGatewayImpl(s2));
        assertTrue(ArmazenamentoArquivo.carregar(arquivo.toString(), s2, contexto2));
        assertEquals(4, s2.listarMembros().size());
        assertTrue(s2.buscar("A2") instanceof Coordenador);       // o cargo promovido foi salvo
        assertTrue(s2.buscar("P1") instanceof Presidente);
        assertTrue(s2.membroPertenceAoComite("A1", "tec"));
        assertTrue(s2.ehCoordenadorDoComite("C1", "tec"));
        assertTrue(contexto2.validarAcesso("C1", "tec"));
        Files.deleteIfExists(arquivo);
    }

    @Test
    void arquivoInconsistenteNaoAlteraOEstado() throws Exception {
        SistemaIEEE s = novoSistema();
        assertThrows(IllegalArgumentException.class, () -> s.restaurar(
                java.util.List.of(new Assessor("Ana", "A1", "", "", HOJE)),
                java.util.List.of(new br.ufc.ieee.gestao.modelo.Comite("tec", "Técnico", "A1"))));
        assertEquals(4, s.listarMembros().size()); // nada mudou
    }

    @Test
    void coordenadorDeComiteNaoPodeSerPromovidoSemSubstituicao() {
        SistemaIEEE s = novoSistema();
        s.criarComite("P1", "tec", "Técnico", "C1");
        assertThrows(IllegalStateException.class, () -> s.promover("P1", "C1"));
        assertTrue(s.ehCoordenador("C1"));
        assertTrue(s.ehCoordenadorDoComite("C1", "tec"));
    }

    @Test
    void arquivoComGestaoInvalidaNaoTrocaMembrosEmUso() throws Exception {
        SistemaIEEE origem = novoSistema();
        origem.criarComite("P1", "tec", "Técnico", "C1");
        ArrayList<Presenca> presencas = new ArrayList<>();
        presencas.add(new Presenca(99, "A1", SituacaoPresenca.PRESENTE));
        DadosGestao dadosInvalidos = new DadosGestao(new ArrayList<>(), new ArrayList<>(), presencas);
        Path arquivo = diretorio.resolve("invalido.dat");
        try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            saida.writeObject(new DadosSistema(origem.listarMembros(), origem.listarComites(), dadosInvalidos));
        }
        SistemaIEEE destino = new SistemaIEEE();
        destino.cadastrarPresidenteInicial("Antigo", "P0", "", "", HOJE);
        ContextoGestao contexto = new ContextoGestao(new MembroGatewayImpl(destino), new ComiteGatewayImpl(destino));
        assertThrows(java.io.IOException.class, () -> ArmazenamentoArquivo.carregar(arquivo.toString(), destino, contexto));
        assertTrue(destino.existeMembro("P0"));
        assertFalse(destino.existeMembro("P1"));
        assertTrue(contexto.obterDados().getDemandas().isEmpty());
    }
}
