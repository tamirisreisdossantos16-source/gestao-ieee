package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import br.ufc.ieee.gestao.modelo.Demanda;
import br.ufc.ieee.gestao.modelo.Reuniao;
import br.ufc.ieee.gestao.modelo.SituacaoPresenca;
import br.ufc.ieee.gestao.modelo.StatusDemanda;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegrasGestaoTest {
    // Fazer depois (Tamiris): repetir os testes com os cadastros reais.
    private final MembroGateway membros = new MembroGateway() {
        public boolean existe(String matricula) { return "coord".equals(matricula) || "ana".equals(matricula) || "bia".equals(matricula); }
        public boolean ehCoordenador(String matricula) { return "coord".equals(matricula); }
        public boolean ehAssessor(String matricula) { return "ana".equals(matricula) || "bia".equals(matricula); }
    };
    private final ComiteGateway comites = new ComiteGateway() {
        public boolean existe(String id) { return "comite".equals(id) || "outro".equals(id); }
        public java.util.List<String> listarMembros(String id) { return new java.util.ArrayList<>(); }
        public boolean membroPertenceAoComite(String matricula, String id) {
            return "comite".equals(id) && ("coord".equals(matricula) || "ana".equals(matricula) || "bia".equals(matricula));
        }
        public boolean ehCoordenadorDoComite(String matricula, String id) { return "coord".equals(matricula) && "comite".equals(id); }
    };

    @Test
    void coordenadorSoCriaDemandaParaSeuComite() {
        GestaoDemandasService servico = new GestaoDemandasService(membros, comites);
        LocalDate prazo = LocalDate.now().plusDays(10);
        assertThrows(SecurityException.class, () -> servico.criar("coord", "outro", "ana", "Tarefa", "", prazo));
        assertThrows(SecurityException.class, () -> servico.criar("ana", "comite", "bia", "Tarefa", "", prazo));
        assertThrows(IllegalArgumentException.class, () -> servico.criar("coord", "comite", "fora", "Tarefa", "", prazo));
        assertTrue(servico.listarTodas().isEmpty());
    }

    @Test
    void assessorAtualizaSomenteSuaDemandaEFeedbackEObrigatorio() {
        GestaoDemandasService servico = new GestaoDemandasService(membros, comites);
        Demanda d = servico.criar("coord", "comite", "ana", "Tarefa", "", LocalDate.now().plusDays(10));
        assertThrows(SecurityException.class, () -> servico.iniciar("bia", d.getId()));
        assertThrows(SecurityException.class, () -> servico.entregar("bia", d.getId()));
        assertEquals(StatusDemanda.PENDENTE, d.getStatus());
        servico.iniciar("ana", d.getId());
        servico.entregar("ana", d.getId());
        assertThrows(IllegalArgumentException.class, () -> servico.concluir("coord", d.getId(), " "));
        assertEquals(StatusDemanda.ENTREGUE, d.getStatus());
        assertThrows(SecurityException.class, () -> servico.concluir("ana", d.getId(), "Tudo certo"));
        servico.concluir("coord", d.getId(), "Tudo certo");
        assertEquals(StatusDemanda.CONCLUIDA, d.getStatus());
        assertEquals("Tudo certo", d.getFeedback());
        assertEquals(1, servico.listarDoResponsavel("ana", "ana").size());
        assertTrue(servico.listarDoResponsavel("bia", "bia").isEmpty());
        assertThrows(SecurityException.class, () -> servico.listarDoResponsavel("bia", "ana"));
        assertThrows(SecurityException.class, () -> servico.listarDoResponsavel("coord", "ana"));
        assertThrows(SecurityException.class, () -> servico.listarDoComite("ana", "comite"));
        assertThrows(SecurityException.class, () -> servico.listarDoComite("coord", "outro"));
        assertEquals(1, servico.listarDoComite("coord", "comite").size());
    }

    @Test
    void presencaExigeCoordenadorEMembroDoComite() {
        GestaoReunioesService servico = new GestaoReunioesService(membros, comites);
        Reuniao r = servico.registrarReuniao("coord", "comite", LocalDate.now(), "Pauta");
        assertThrows(SecurityException.class, () -> servico.lancarPresenca("ana", r.getId(), "ana", SituacaoPresenca.PRESENTE));
        assertThrows(IllegalArgumentException.class, () -> servico.lancarPresenca("coord", r.getId(), "fora", SituacaoPresenca.FALTA));
        servico.lancarPresenca("coord", r.getId(), "ana", SituacaoPresenca.FALTA);
        servico.lancarPresenca("coord", r.getId(), "ana", SituacaoPresenca.FALTA_JUSTIFICADA);
        assertEquals(1, servico.listarPresencas(r.getId()).size());
        assertEquals(0, servico.contarFaltas("ana", servico.listarTodas()));
    }

    @Test
    void relatorioSoPodeSerConsultadoPeloCoordenadorDoComite() {
        GestaoDemandasService demandas = new GestaoDemandasService(membros, comites);
        GestaoReunioesService reunioes = new GestaoReunioesService(membros, comites);
        RelatorioTrimestralService relatorios = new RelatorioTrimestralService(demandas, reunioes);
        LocalDate hoje = LocalDate.now();
        assertThrows(SecurityException.class, () -> relatorios.gerar("ana", "comite", hoje, hoje, hoje));
        assertThrows(SecurityException.class, () -> relatorios.gerar("coord", "outro", hoje, hoje, hoje));
        assertEquals(0, relatorios.gerar("coord", "comite", hoje, hoje, hoje).demandasCriadas());
    }
}
