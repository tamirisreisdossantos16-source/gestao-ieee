package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.ContextoGestao;
import br.ufc.ieee.gestao.integracao.DadosGestao;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import br.ufc.ieee.gestao.modelo.Demanda;
import br.ufc.ieee.gestao.modelo.Presenca;
import br.ufc.ieee.gestao.modelo.Reuniao;
import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestral;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class FrequenciaPersistenciaTest {
    @TempDir Path diretorio;

    private final MembroGateway membros = new MembroGateway() {
        public boolean existe(String matricula) { return true; }
        public boolean ehCoordenador(String matricula) { return true; }
        public boolean ehAssessor(String matricula) { return false; }
    };
    private final ComiteGateway comites = new ComiteGateway() {
        public boolean existe(String id) { return true; }
        public java.util.List<String> listarMembros(String id) { return new java.util.ArrayList<>(); }
        public boolean membroPertenceAoComite(String matricula, String id) { return true; }
        public boolean ehCoordenadorDoComite(String matricula, String id) { return true; }
    };

    @Test
    void faltasJustificadasNaoDiminuemFrequencia() {
        RelatorioTrimestral.FrequenciaMembro f = new RelatorioTrimestral.FrequenciaMembro("123", 2, 1, 5);
        assertEquals(100.0 * 2 / 3, f.percentualFrequencia(), 0.001);
        RelatorioTrimestral.FrequenciaMembro apenasJustificadas = new RelatorioTrimestral.FrequenciaMembro("123", 0, 0, 1);
        assertFalse(apenasJustificadas.temFrequencia());
        assertThrows(IllegalStateException.class, () -> apenasJustificadas.percentualFrequencia());
    }

    @Test
    void salvaCarregaDatasPresencasEContinuaSequenciaDeIds() throws Exception {
        List<Demanda> demandas = new ArrayList<>();
        Demanda d = new Demanda(4, "c", "123", "Tarefa", "", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1));
        d.registrarEntrega();
        d.concluir("Muito bom", LocalDate.of(2026, 1, 15));
        demandas.add(d);
        List<Reuniao> reunioes = new ArrayList<>();
        reunioes.add(new Reuniao(8, "c", LocalDate.of(2026, 1, 10), "Pauta"));
        List<Presenca> presencas = new ArrayList<>();
        presencas.add(new Presenca(8, "123", SituacaoPresenca.FALTA_JUSTIFICADA));
        ContextoGestao original = new ContextoGestao(membros, comites);
        original.restaurarDados(new DadosGestao(demandas, reunioes, presencas));
        String arquivo = diretorio.resolve("dados.dat").toString();
        original.salvar(arquivo);
        ContextoGestao novo = new ContextoGestao(membros, comites);
        novo.carregar(arquivo);
        DadosGestao dados = novo.obterDados();
        assertEquals(LocalDate.of(2026, 1, 15), dados.getDemandas().get(0).getDataConclusao());
        assertEquals("Muito bom", dados.getDemandas().get(0).getFeedback());
        assertEquals(br.ufc.ieee.gestao.modelo.StatusDemanda.CONCLUIDA, dados.getDemandas().get(0).getStatus());
        assertEquals(SituacaoPresenca.FALTA_JUSTIFICADA, dados.getPresencas().get(0).getSituacao());
        GestaoReunioesService servico = new GestaoReunioesService(membros, comites);
        servico.restaurar(dados.getReunioes(), dados.getPresencas());
        assertEquals(9, servico.registrarReuniao("coord", "c", LocalDate.of(2026, 2, 1), "Nova").getId());
    }

    @Test
    void presencaInvalidaNaoApagaDadosExistentes() {
        GestaoReunioesService servico = new GestaoReunioesService(membros, comites);
        Reuniao r = servico.registrarReuniao("coord", "c", LocalDate.of(2026, 1, 1), "Pauta");
        servico.lancarPresenca("coord", r.getId(), "123", SituacaoPresenca.PRESENTE);
        assertThrows(IllegalArgumentException.class, () -> servico.lancarPresenca("coord", r.getId(), "123", null));
        assertThrows(IllegalArgumentException.class, () -> servico.lancarPresenca("coord", r.getId(), "123", "DESCONHECIDA"));
        assertEquals(SituacaoPresenca.PRESENTE, servico.listarPresencas(r.getId()).get(0).getSituacao());
    }
}
