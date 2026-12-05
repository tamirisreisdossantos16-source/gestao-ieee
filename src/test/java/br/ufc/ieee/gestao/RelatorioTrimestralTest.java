package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.modelo.Demanda;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestral;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RelatorioTrimestralTest {
    @Test
    void contaPelasDatasEReconstróiAtrasosNoFimDoTrimestre() {
        List<Demanda> lista = new ArrayList<>();
        Demanda anterior = demanda(1, "2025-12-01", "2026-01-10");
        anterior.registrarEntrega();
        anterior.concluir("feito", LocalDate.parse("2026-02-01"));
        lista.add(anterior);
        Demanda concluidaDepois = demanda(2, "2026-01-01", "2026-02-01");
        concluidaDepois.registrarEntrega();
        concluidaDepois.concluir("feito depois", LocalDate.parse("2026-04-01"));
        lista.add(concluidaDepois);
        lista.add(demanda(3, "2026-03-31", "2026-06-01"));
        lista.add(demanda(4, "2026-04-01", "2026-04-02"));

        GestaoDemandasService demandas = new GestaoDemandasService(null, null) {
            @Override
            public List<Demanda> listarDoComite(String coordenador, String idComite) { return lista; }
        };
        RelatorioTrimestralService servico = new RelatorioTrimestralService(
                demandas, new GestaoReunioesService(null, null));
        RelatorioTrimestral resultado = servico.gerar("coord", "comite", LocalDate.parse("2026-01-01"),
                LocalDate.parse("2026-03-31"), LocalDate.parse("2026-05-01"));

        assertEquals(2, resultado.demandasCriadas());
        assertEquals(1, resultado.demandasConcluidas());
        assertEquals(1, resultado.demandasAtrasadas());
        assertEquals(1, resultado.feedbacks().size());
        assertEquals(LocalDate.parse("2026-03-31"), resultado.dataConsulta());
    }

    @Test
    void prazoNoDiaNaoEstaAtrasadoEConclusaoNoDiaEncerraAtraso() {
        Demanda d = demanda(1, "2026-01-01", "2026-03-01");
        assertFalse(d.estaAtrasada(LocalDate.parse("2026-03-01")));
        assertTrue(d.estaAtrasada(LocalDate.parse("2026-03-02")));
        d.registrarEntrega();
        d.concluir("feito", LocalDate.parse("2026-03-04"));
        assertTrue(d.estaAtrasada(LocalDate.parse("2026-03-03")));
        assertFalse(d.estaAtrasada(LocalDate.parse("2026-03-04")));
    }

    @Test
    void periodoEmAndamentoUsaHojeComoDataDeConsulta() {
        GestaoDemandasService demandas = new GestaoDemandasService(null, null) {
            @Override
            public List<Demanda> listarDoComite(String coordenador, String idComite) {
                List<Demanda> lista = new ArrayList<>();
                lista.add(demanda(1, "2026-01-01", "2026-02-01"));
                return lista;
            }
        };
        RelatorioTrimestralService servico = new RelatorioTrimestralService(demandas, new GestaoReunioesService(null, null));
        RelatorioTrimestral resultado = servico.gerar("coord", "comite", LocalDate.parse("2026-01-01"),
                LocalDate.parse("2026-03-31"), LocalDate.parse("2026-02-01"));
        assertEquals(LocalDate.parse("2026-02-01"), resultado.dataConsulta());
        assertEquals(0, resultado.demandasAtrasadas());
    }

    @Test
    void rejeitaConclusaoAntesDaCriacao() {
        Demanda demanda = demanda(1, "2026-01-01", "2026-02-01");
        demanda.registrarEntrega();
        assertThrows(IllegalArgumentException.class,
                () -> demanda.concluir("feito", LocalDate.parse("2025-12-31")));
    }

    private Demanda demanda(long id, String criacao, String prazo) {
        return new Demanda(id, "comite", "123", "Tarefa", "", LocalDate.parse(prazo), LocalDate.parse(criacao));
    }
}
